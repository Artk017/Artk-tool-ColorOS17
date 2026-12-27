#!/usr/bin/env python3
"""发布版字符串封装：源码保持明文，构建时临时加密，构建后无条件还原。

用法（项目根目录执行）：
    python hooklab/tools/seal_strings.py apply      # 加密源码与资源（备份到 hooklab/cache/seal_backup）
    python hooklab/tools/seal_strings.py restore   # 还原源码与资源
    python hooklab/tools/seal_strings.py build     # apply -> assembleRelease -> restore -> 产出 APK
    python hooklab/tools/seal_strings.py audit <apk>  # 检查 APK 内是否残留功能名/锚点明文

密文格式与 app/src/main/java/com/artk/tool/core/SecretStrings.kt 的 S.d() 严格对应。
加密范围：Kotlin 全部字符串字面量（含模板与三引号原始串）、UI 字符串资源值、
hookPoint 详细说明（置空）、getString(R.string.) 读取点（改走解密包装 rs()）。
"""
import argparse
import base64
import glob
import html
import json
import os
import re
import shutil
import struct
import subprocess
import sys
import zipfile

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
JAVA_ROOT = os.path.join(ROOT, 'app', 'src', 'main', 'java')
RES_ROOT = os.path.join(ROOT, 'app', 'src', 'main', 'res')
BACKUP = os.path.join(ROOT, 'hooklab', 'cache', 'seal_backup')
STATE = os.path.join(BACKUP, '.state.json')
CACHE = os.path.join(ROOT, 'hooklab', 'cache')
CATALOG = os.path.join(JAVA_ROOT, 'com', 'artk', 'tool', 'core', 'FeatureCatalog.kt')

PREFIX = 'AS1:'
SEED = 0x5A17C0DE
MULT = 1103515245
INC = 12345
MASK = 0x7FFFFFFF

SKIP_FILES = {'com/artk/tool/core/SecretStrings.kt'}
SKIP_RES_NAMES = {'app_name', 'xposed_description'}

RES_ENTRY = re.compile(r'(<string name="([^"]+)">)(.*?)(</string>)')
CJK = re.compile(r'[\u4e00-\u9fff]')
CJK_BYTES = re.compile(rb'(?:[\xe4-\xe9][\x80-\xbf]{2}){3,}')
INTERP_NAME = re.compile(r'\$[A-Za-z_][A-Za-z0-9_]*')
ANNOT_START = re.compile(r'@[A-Za-z][A-Za-z0-9_.]*\s*\(')
ESCAPES = {'n': '\n', 't': '\t', 'r': '\r', 'b': '\b', '0': '\0'}


def seal(text):
    seed = SEED
    out = bytearray()
    for b in text.encode('utf-8'):
        seed = (seed * MULT + INC) & MASK
        out.append(b ^ ((seed >> 16) & 0xFF))
    return PREFIX + base64.b64encode(bytes(out)).decode('ascii')


def skip_string(src, i):
    """从 i 处的引号跳到字面量结束，处理三引号、转义与插值内的嵌套引号。"""
    raw = src.startswith('"""', i)
    q = '"""' if raw else '"'
    j, n = i + len(q), len(src)
    while j < n:
        if raw:
            if src.startswith('"""', j):
                return j + 3
        else:
            if src[j] == '"':
                return j + 1
            if src[j] == '\\':
                j += 2
                continue
        if src[j] == '$' and j + 1 < n and src[j + 1] == '{':
            j = find_interp_end(src, j + 1)
            continue
        j += 1
    return n


def find_interp_end(src, brace):
    """brace 指向 ${ 的 {，返回匹配 } 之后的位置。"""
    depth, j, n = 1, brace + 1, len(src)
    while j < n and depth:
        c = src[j]
        if c == '"':
            j = skip_string(src, j)
            continue
        if c == '{':
            depth += 1
        elif c == '}':
            depth -= 1
        j += 1
    return j


def scan_literal(src, start, stats):
    """解析一个字符串字面量，静态片段加密、插值片段递归加密后按 String 拼接。"""
    raw = src.startswith('"""', start)
    q = '"""' if raw else '"'
    parts, buf = [], []
    i, n = start + len(q), len(src)
    while i < n:
        if raw:
            if src.startswith('"""', i):
                break
        else:
            if src[i] == '"':
                break
            if src[i] == '\\' and i + 1 < n:
                buf.append(ESCAPES.get(src[i + 1], src[i + 1]))
                i += 2
                continue
        if src[i] == '$' and i + 1 < n:
            if src[i + 1] == '{':
                end = find_interp_end(src, i + 1)
                inner = seal_literals(src[i + 2:end - 1], stats)
                parts.append(('s', ''.join(buf))); buf = []
                parts.append(('d', '(' + inner + ')'))
                i = end
                continue
            m = INTERP_NAME.match(src, i)
            if m:
                parts.append(('s', ''.join(buf))); buf = []
                parts.append(('d', '(' + m.group(0)[1:] + ')'))
                i = m.end()
                continue
        buf.append(src[i])
        i += 1
    parts.append(('s', ''.join(buf)))
    out = []
    for kind, text in parts:
        if kind == 's':
            if text:
                out.append('S.d("%s")' % seal(text))
        else:
            out.append('("" + %s)' % text)
    replacement = ' + '.join(out) if out else '""'
    if ' + ' in replacement:
        replacement = '(' + replacement + ')'
    end = i + len(q) if i < n else n
    stats['sealed'] += 1
    if len(out) > 1:
        stats['sealed_templates'] += 1
    if raw:
        stats['sealed_raw'] += 1
    return replacement, end


def seal_literals(src, stats):
    """词法级扫描：跳过注释与注解参数，其余字符串字面量全部封装。"""
    out, i, n = [], 0, len(src)
    while i < n:
        c = src[i]
        if c == '/' and i + 1 < n and src[i + 1] == '/':
            j = src.find('\n', i)
            j = n if j < 0 else j
            out.append(src[i:j]); i = j
            continue
        if c == '/' and i + 1 < n and src[i + 1] == '*':
            j = src.find('*/', i + 2)
            j = n if j < 0 else j + 2
            out.append(src[i:j]); i = j
            continue
        m = ANNOT_START.match(src, i)
        if m:
            j = src.find(')', m.end())
            if j >= 0:
                out.append(src[i:j + 1]); i = j + 1
                continue
        if c == '"':
            rep, j = scan_literal(src, i, stats)
            out.append(rep); i = j
            continue
        out.append(c); i += 1
    return ''.join(out)


def transform_kotlin(src, rel, stats):
    # 1. 加密前先剥离 hookPoint 详细说明（含转义引号的长串也能正确匹配）
    lines = src.split('\n')
    for k, l in enumerate(lines):
        if re.search(r'\bhookPoint\s*=', l):
            l2, n = re.subn(r'(hookPoint\s*=\s*)"(?:\\.|[^"\\\n])*"', r'\1""', l)
            if n:
                lines[k] = l2
                stats['hookPoint_stripped'] += n
    out = seal_literals('\n'.join(lines), stats)

    # 2. const val 不能调用运行期函数，统一降级
    out, n = re.subn(r'\bconst val\b', 'val', out)
    stats['const_to_val'] += n

    # 3. 含 R.string 的行：资源读取改走解封包装 rs()
    lines = out.split('\n')
    for k, l in enumerate(lines):
        if 'R.string' in l:
            l2, n = re.subn(r'(\b\w+)\.getString\(', r'\1.rs(', l)
            if n:
                lines[k] = l2
                stats['rs_calls'] += n
    out = '\n'.join(lines)
    if out == src:
        return src

    # 4. 补 import
    lines = out.split('\n')
    imports = []
    if 'S.d(' in out and not any(l.strip() == 'import com.artk.tool.core.S' for l in lines):
        imports.append('import com.artk.tool.core.S')
    if '.rs(' in out and not any(l.strip() == 'import com.artk.tool.core.rs' for l in lines):
        imports.append('import com.artk.tool.core.rs')
    if imports:
        for i, l in enumerate(lines):
            if l.startswith('package '):
                lines[i + 1:i + 1] = imports
                break
    return '\n'.join(lines)


def transform_xml(src, stats):
    def sub(m):
        head, name, value, tail = m.group(1), m.group(2), m.group(3), m.group(4)
        if name in SKIP_RES_NAMES or not value:
            return m.group(0)
        stats['res_sealed'] += 1
        return head + seal(html.unescape(value)) + tail
    return RES_ENTRY.sub(sub, src)


def targets():
    files = []
    for path in glob.glob(os.path.join(JAVA_ROOT, '**', '*.kt'), recursive=True):
        rel = os.path.relpath(path, ROOT).replace('\\', '/')
        if rel.split('app/src/main/java/')[-1] in SKIP_FILES:
            continue
        files.append(('kt', path, rel))
    for path in glob.glob(os.path.join(RES_ROOT, 'values*', 'strings*.xml')):
        rel = os.path.relpath(path, ROOT).replace('\\', '/')
        files.append(('xml', path, rel))
    return files


def new_stats():
    return dict(sealed=0, sealed_templates=0, sealed_raw=0, res_sealed=0,
                hookPoint_stripped=0, const_to_val=0, rs_calls=0, files=[])


def apply():
    if os.path.exists(STATE):
        raise SystemExit('已处于加密状态，请先执行 restore')
    # 源码必须处于明文态才能安全清理陈旧备份
    if 'S.d("AS1:' in open(CATALOG, encoding='utf-8').read():
        raise SystemExit('源码仍是加密态，请先执行 restore')
    if os.path.isdir(BACKUP):
        shutil.rmtree(BACKUP, ignore_errors=True)
    stats = new_stats()
    for kind, path, rel in targets():
        src = open(path, encoding='utf-8').read()
        out = transform_kotlin(src, rel, stats) if kind == 'kt' else transform_xml(src, stats)
        if out == src:
            continue
        dst = os.path.join(BACKUP, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copy2(path, dst)
        with open(path, 'w', encoding='utf-8', newline='\n') as f:
            f.write(out)
        stats['files'].append(rel)
    with open(STATE, 'w', encoding='utf-8') as f:
        json.dump(stats, f, ensure_ascii=False, indent=2)
    print('已加密 %d 个文件：Kotlin 常量 %d（模板 %d / 原始串 %d）、资源值 %d、'
          'hookPoint 剥离 %d、const→val %d、rs 包装 %d'
          % (len(stats['files']), stats['sealed'], stats['sealed_templates'],
             stats['sealed_raw'], stats['res_sealed'], stats['hookPoint_stripped'],
             stats['const_to_val'], stats['rs_calls']))


def restore():
    if not os.path.exists(STATE):
        print('无需还原')
        return
    n = 0
    for base, _, names in os.walk(BACKUP):
        for name in names:
            if name == '.state.json':
                continue
            src = os.path.join(base, name)
            rel = os.path.relpath(src, BACKUP)
            shutil.copy2(src, os.path.join(ROOT, rel))
            n += 1
    # 状态文件先删，保证即使目录被占用也不会卡住下一次构建
    try:
        os.remove(STATE)
    except OSError as e:
        print('警告：状态文件删除失败: %s' % e)
    shutil.rmtree(BACKUP, ignore_errors=True)
    print('已还原 %d 个文件' % n)


def build():
    apply()
    try:
        if os.name == 'nt':
            cmd = ['cmd', '/c', 'gradlew.bat', ':app:assembleRelease', '--console=plain']
        else:
            cmd = [os.path.join(ROOT, 'gradlew'), ':app:assembleRelease', '--console=plain']
        r = subprocess.run(cmd, cwd=ROOT)
        if r.returncode != 0:
            raise SystemExit('assembleRelease 失败（源码已还原）')
    finally:
        restore()
    src = os.path.join(ROOT, 'app', 'build', 'outputs', 'apk', 'release', 'app-release.apk')
    if not os.path.exists(src):
        raise SystemExit('未找到 release APK: ' + src)
    ver = re.search(r'versionName\s*=\s*"([^"]+)"',
                    open(os.path.join(ROOT, 'app', 'build.gradle.kts'), encoding='utf-8').read()).group(1)
    dst = os.path.join(CACHE, 'Android-Artk-tool-%s-release.apk' % ver)
    shutil.copy2(src, dst)
    mapping = os.path.join(ROOT, 'app', 'build', 'outputs', 'mapping', 'release', 'mapping.txt')
    if os.path.exists(mapping):
        shutil.copy2(mapping, os.path.join(CACHE, 'mapping-%s-release.txt' % ver))
    print('发布 APK: %s (%d B)' % (dst, os.path.getsize(dst)))


def dex_strings(data):
    """解析 DEX string_ids，只检查真正的字符串常量池，避开二进制巧合。"""
    size, off = struct.unpack_from('<II', data, 0x38)
    def uleb(b, p):
        v, s = 0, 0
        while True:
            x = b[p]; p += 1
            v |= (x & 0x7f) << s; s += 7
            if not x & 0x80:
                return v, p
    for i in range(size):
        p = struct.unpack_from('<I', data, off + i * 4)[0]
        n, p = uleb(data, p)
        yield data[p:p + n].decode('utf-8', errors='replace')


def audit(apk):
    catalog = open(CATALOG, encoding='utf-8').read()
    probes = set(re.findall(r'"((?:\\.|[^"\\\n])*)"', catalog))
    probes |= {'sj6', 'dh6', 'x5.a', 'getIsMem', 'UniPopupPresets', 'OplusClearAllPanelView',
               'wechat_anti_revoke', 'qq_save_favorite_emoticon', 'launcher_ram_in_recents',
               'OPlusPackageInstallerActivity', 'SharePanelSceneData', 'VasExtensionDownloader'}
    # 资源探针只收中文长串：英文译文里全是 Settings/OK/Cancel 之类通用词，
    # 在第三方库字符串池中会大量误报，不能作为「功能名称明文」的判据。
    for f in glob.glob(os.path.join(RES_ROOT, 'values*', 'strings*.xml')):
        for _, name, value, _ in RES_ENTRY.findall(open(f, encoding='utf-8').read()):
            v = html.unescape(value) if value else ''
            if name in SKIP_RES_NAMES:
                probes.discard(v)  # Manifest 引用，系统/框架直接读取，必须明文
            elif CJK.search(v) and len(v) >= 4:
                probes.add(v)
    probes = {p for p in probes if p and not p.startswith(PREFIX)}
    short = {p for p in probes if len(p) < 4 and p.isascii()}
    longp = probes - short
    hits, cjk_samples = [], []
    with zipfile.ZipFile(apk) as z:
        for name in z.namelist():
            data = z.read(name)
            if name.endswith('.dex'):
                strs = [s for s in dex_strings(data) if not s.startswith(PREFIX)]
                joined = '\x00'.join(strs)
                exact = set(strs)
                for p in short:
                    if p in exact:
                        hits.append((name, p, '<独立字符串常量>'))
                for p in longp:
                    idx = joined.find(p)
                    if idx >= 0:
                        hits.append((name, p, joined[max(0, idx - 30):idx + 60].replace('\x00', ' ')))
                for s in strs:
                    if CJK.search(s):
                        cjk_samples.append((name, s[:80]))
                        break
            elif name.endswith('.arsc'):
                for p in longp:
                    if p.encode('utf-8') in data or p.encode('utf-16le') in data:
                        hits.append((name, p, '<resources.arsc 字符串池>'))
            elif name.startswith('assets/') or (name.startswith('META-INF/xposed/') and name != 'META-INF/xposed/scope.list'):
                for p in longp:
                    if p.encode('utf-8') in data:
                        hits.append((name, p, '<明文文件>'))
    if hits:
        print('发现 %d 处明文残留：' % len(hits))
        for name, p, ctx in hits[:40]:
            print('  ', name, '|', p, '|', repr(ctx))
        sys.exit(1)
    print('明文审计通过：%d 个功能名/分类名/id/中文清单/宿主锚点均未出现在 DEX 字符串池、资源表与模块元数据中' % len(probes))
    if cjk_samples:
        print('DEX 字符串池仍含中文的条目（第三方组件或系统文案，需人工确认）：')
        for name, sample in cjk_samples[:10]:
            print('  ', name, '|', repr(sample))


if __name__ == '__main__':
    p = argparse.ArgumentParser()
    p.add_argument('command', choices=['apply', 'restore', 'build', 'audit'])
    p.add_argument('apk', nargs='?')
    a = p.parse_args()
    if a.command == 'apply':
        apply()
    elif a.command == 'restore':
        restore()
    elif a.command == 'build':
        build()
    else:
        if not a.apk:
            raise SystemExit('audit 需要 APK 路径')
        audit(a.apk)
