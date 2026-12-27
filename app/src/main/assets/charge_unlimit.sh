#!/system/bin/sh
# Artk Tool · charge unlimit daemon (root side, non-persistent)
#
# 思路与剥离清单参考 oplus-charge-unthrottle v2.1 / OPLUS-ChargeGuard：
# OPlus 充电驱动按 /proc/oplus-votable/<项>/ 的投票取 Min/Max/Set_any 决定电流上限，
# root 无法单独撤回某张票，只能按原规则重算剩余票后写 force_val + force_active。
# 只剥离系统策略票（亮屏/降温/应用层限流），保留 BCC/STEP/EIS/温度分档等电池自身保护。
#
# 注：源头方案（/proc/shell-temp 伪装壳温、ctl.stop thermal-engine）在本机
# u:r:ksu:s0 上下文下均被 SELinux/属性服务拒绝，属于 KSU 模块脚本才能做的层级，
# 因此本守护只做投票器层干预，且保持完全可逆。
V=/proc/oplus-votable
D=/data/user/0/com.artk.tool/files
S=$D/artk_charge_forced.list
P=$D/artk_charge.pid
BT=/sys/class/power_supply/battery/temp
UT=/sys/class/power_supply/usb/temp
ST=/sys/class/power_supply/battery/status
BATT_LIMIT=450
USB_LIMIT=600
HYST=30
PROTECT_HITS=3
RELEASE_HITS=6
PROTECT_HOLD=45

# 完全撤销干预（保留 PID 文件：守护仍在跑，温度回落后重新接管）
revert_all() {
  if [ -f "$S" ]; then
    while IFS= read -r n; do
      [ -n "$n" ] && echo 0 > "$V/$n/force_active" 2>/dev/null
    done < "$S"
    rm -f "$S"
  fi
  rm -f "$S.new"
}

release() {
  revert_all
  rm -f "$P"
}
trap 'release; exit 0' INT TERM

echo $$ > "$P"

# 按原规则对「未被剥离且 en=1」的票重新选举
recalc() {
  awk -v drop="$3" -v rule="$2" '
    BEGIN { n=split(drop,d," "); for(i=1;i<=n;i++) D[d[i]]=1; found=0 }
    /en=1 / {
      voter=$2; sub(/:$/,"",voter)
      val=0
      for(i=1;i<=NF;i++) if($i ~ /^v=/) { split($i,b,"="); val=b[2]+0 }
      if (D[voter]) next
      if (!found || (rule=="Min" && val<best) || (rule=="Max" && val>best) || rule=="Set_any") { best=val; found=1 }
    }
    END { if (found) print best }
  ' "$V/$1/status" 2>/dev/null
}

# $1=投票项 $2=规则 $3=剥离票 $4=剥离后无票时的中性值（可空）
force() {
  [ -d "$V/$1" ] || return
  val=$(recalc "$1" "$2" "$3")
  [ -z "$val" ] && val="$4"
  [ -z "$val" ] && return
  echo "$val" > "$V/$1/force_val" 2>/dev/null || return
  echo 1 > "$V/$1/force_active" 2>/dev/null || return
  echo "$1" >> "$S.new"
}

force_all() {
  rm -f "$S.new"
  force COOL_DOWN Min "USER_VOTER" 0
  force VOOC_CURR Min "HIDL_VOTER USER_VOTER SLOW_CHG_VOTER"
  force PPS_CURR Min "HIDL_VOTER LED_ON_VOTER"
  force UFCS_CURR Min "HIDL_VOTER"
  force WIRED_ICL Min "HIDL_VOTER COOL_DOWN_VOTER STRATEGY_VOTER USER_VOTER"
  force WIRED_FCC Min "LED_ON_VOTER USER_VOTER"
  force VOOC_DISABLE Set_any "SHELL_TEMP_VOTER" 0
  [ -f "$S.new" ] && mv "$S.new" "$S"
}

off=0; over=0; under=0; protect=0; protect_since=0
while true; do
  bt=$(cat "$BT" 2>/dev/null)
  ut=$(cat "$UT" 2>/dev/null)
  st=$(cat "$ST" 2>/dev/null)
  # 读不到温度视为超温，立即交还系统
  [ -z "$bt" ] && bt=999
  [ -z "$ut" ] && ut=999
  now=$(date +%s)

  # ---- 分级过温保护：连续越线才撤销，回落需连续确认 + 最短保持 ----
  if [ "$bt" -ge "$BATT_LIMIT" ] || [ "$ut" -ge "$USB_LIMIT" ]; then
    over=$((over+1)); under=0
  elif [ "$bt" -lt "$((BATT_LIMIT-HYST))" ] && [ "$ut" -lt "$((USB_LIMIT-HYST))" ]; then
    under=$((under+1)); over=0
  else
    over=0; under=0
  fi
  if [ "$over" -ge "$PROTECT_HITS" ] && [ "$protect" = 0 ]; then
    protect=1; protect_since=$now; over=0
    revert_all
  fi
  if [ "$protect" = 1 ] && [ "$under" -ge "$RELEASE_HITS" ] && [ $((now-protect_since)) -ge "$PROTECT_HOLD" ]; then
    protect=0; under=0
  fi

  # ---- 拔线：连续 3 秒未充电判定拔线，撤销全部强制 ----
  if [ "$st" != "Charging" ] && [ "$st" != "Full" ]; then
    off=$((off+1))
  else
    off=0
  fi
  if [ "$off" -ge 3 ]; then
    revert_all
    protect=0; sleep 3; continue
  fi

  if [ "$protect" = 0 ]; then force_all; fi
  sleep 1
done
