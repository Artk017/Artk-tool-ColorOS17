package com.tencent.mobileqq.sharepanel.share.data;

import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import com.tencent.guild.api.msg.impl.GuildMsgElementApiImpl;
import com.tencent.luggage.wxa.vf.h0;
import com.tencent.mobileqq.aio.msg.AIOMsgItem;
import com.tencent.mobileqq.aio.utils.ap;
import com.tencent.mobileqq.filemanager.util.am;
import com.tencent.mobileqq.filemanager.util.s;
import com.tencent.mobileqq.qfix.redirect.IPatchRedirector;
import com.tencent.mobileqq.qfix.redirect.PatchRedirectCenter;
import com.tencent.mobileqq.sharepanel.share.ShareDataUtils;
import com.tencent.qqnt.aio.atom.data.m;
import com.tencent.qqnt.aio.atom.data.t;
import com.tencent.qqnt.kernel.nativeinterface.FileElement;
import com.tencent.qqnt.kernel.nativeinterface.MsgConstant;
import com.tencent.qqnt.kernel.nativeinterface.MsgElement;
import com.tencent.qqnt.kernel.nativeinterface.MsgRecord;
import com.tencent.qqnt.kernel.nativeinterface.PicElement;
import com.tencent.qqnt.msg.data.g;
import com.tencent.qqnt.msg.i;
import com.tencent.thumbplayer.api.common.TPErrorType;
import java.io.File;
import java.util.HashMap;
import kotlin.Metadata;
import kotlin.coroutines.Continuation;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.SourceDebugExtension;
import kotlinx.parcelize.Parcelize;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;
import p025mqq.util.WeakReference;

/* JADX INFO: compiled from: P */
/* JADX INFO: loaded from: classes7.dex */
@Parcelize
@Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0087\b\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u0003:\u0001\u0004¨\u0006\u0005"}, d2 = {"Lcom/tencent/mobileqq/sharepanel/share/data/ImageShareData;", "Lcom/tencent/mobileqq/sharepanel/share/data/BaseShareData;", "Lcom/tencent/mobileqq/sharepanel/share/data/BaseExternalShareData;", "Lcom/tencent/mobileqq/sharepanel/share/data/a;", "a", "qq-sharepanel-api_release"}, k = 1, mv = {1, 9, 0})
public final /* data */ class ImageShareData implements BaseShareData, BaseExternalShareData, com.tencent.mobileqq.sharepanel.share.data.a {
    static IPatchRedirector $redirector_;

    @NotNull
    public static final Parcelable.Creator<ImageShareData> CREATOR;

    /* JADX INFO: renamed from: w, reason: collision with root package name */
    @NotNull
    public static final a f359062w;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    @NotNull
    private String f359063d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    private int f359064e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    private int f359065f;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    @Nullable
    private String f359066h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    @Nullable
    private String f359067i;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    @Nullable
    private BizShareData f359068m;

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    @Nullable
    private AIOShareData f359069n;

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    @Nullable
    private QRScanShareData f359070o;

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    private boolean f359071p;

    /* JADX INFO: renamed from: q, reason: collision with root package name */
    private boolean f359072q;

    /* JADX INFO: renamed from: r, reason: collision with root package name */
    @Nullable
    private WeakReference<View> f359073r;

    /* JADX INFO: renamed from: s, reason: collision with root package name */
    private int f359074s;

    /* JADX INFO: renamed from: t, reason: collision with root package name */
    @Nullable
    private g f359075t;

    /* JADX INFO: renamed from: u, reason: collision with root package name */
    @NotNull
    private String f359076u;

    /* JADX INFO: renamed from: v, reason: collision with root package name */
    @Nullable
    private Bitmap f359077v;

    /* JADX INFO: compiled from: P */
    @SourceDebugExtension({"SMAP\nImageShareData.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ImageShareData.kt\ncom/tencent/mobileqq/sharepanel/share/data/ImageShareData$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,180:1\n1855#2,2:181\n*S KotlinDebug\n*F\n+ 1 ImageShareData.kt\ncom/tencent/mobileqq/sharepanel/share/data/ImageShareData$Companion\n*L\n74#1:181,2\n*E\n"})
    public static final class a {
        static IPatchRedirector $redirector_;

        a() {
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 1)) {
                return;
            }
            iPatchRedirector.redirect((short) 1, (Object) this);
        }

        public static ImageShareData b(a aVar, AIOMsgItem msgItem, BizShareData bizShareData, int i16, Object obj) {
            ImageShareData imageShareData;
            FileElement fileElement;
            PicElement picElement;
            BizShareData bizShareData2 = (i16 & 2) != 0 ? new BizShareData(new HashMap()) : bizShareData;
            aVar.getClass();
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 3)) {
                return (ImageShareData) iPatchRedirector.redirect((short) 3, (Object) aVar, (Object) msgItem, (Object) bizShareData2);
            }
            Intrinsics.checkNotNullParameter(msgItem, "msgItem");
            MsgElement firstTypeElement = msgItem.getFirstTypeElement(2);
            if (firstTypeElement != null && (picElement = firstTypeElement.picElement) != null) {
                return ImageShareData.f359062w.a(picElement, bizShareData2, AIOShareData.f359017o.a(msgItem), ShareDataUtils.f358994a.h(msgItem.getMsgRecord()));
            }
            MsgElement firstTypeElement2 = msgItem.getFirstTypeElement(3);
            if (firstTypeElement2 == null || (fileElement = firstTypeElement2.fileElement) == null) {
                imageShareData = null;
            } else {
                Intrinsics.checkNotNull(fileElement);
                String filePath = fileElement.filePath;
                Intrinsics.checkNotNullExpressionValue(filePath, "filePath");
                Integer picWidth = fileElement.picWidth;
                Intrinsics.checkNotNullExpressionValue(picWidth, "picWidth");
                int iIntValue = picWidth.intValue();
                Integer picHeight = fileElement.picHeight;
                Intrinsics.checkNotNullExpressionValue(picHeight, "picHeight");
                imageShareData = new ImageShareData(filePath, iIntValue, picHeight.intValue(), "", "", bizShareData2, AIOShareData.f359017o.a(msgItem), null, false, MsgConstant.KRMFILETHUMBSIZE384, null);
                imageShareData.o(true);
            }
            return imageShareData == null ? new ImageShareData("", 0, 0, null, null, bizShareData2, AIOShareData.f359017o.a(msgItem), null, false, 408, null) : imageShareData;
        }

        public static /* synthetic */ ImageShareData c(a aVar, PicElement picElement, BizShareData bizShareData, AIOShareData aIOShareData, boolean z16, int i16, Object obj) {
            if ((i16 & 2) != 0) {
                bizShareData = new BizShareData(new HashMap());
            }
            if ((i16 & 4) != 0) {
                aIOShareData = null;
            }
            if ((i16 & 8) != 0) {
                z16 = false;
            }
            return aVar.a(picElement, bizShareData, aIOShareData, z16);
        }

        @NotNull
        public final ImageShareData a(@NotNull PicElement picElement, @Nullable BizShareData bizShareData, @Nullable AIOShareData aIOShareData, boolean z16) {
            String str;
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 2)) {
                return (ImageShareData) iPatchRedirector.redirect((short) 2, this, picElement, bizShareData, aIOShareData, Boolean.valueOf(z16));
            }
            Intrinsics.checkNotNullParameter(picElement, "picElement");
            String strA = !z16 ? ap.a(picElement) : ap.b(picElement);
            String str2 = "";
            if (strA == null) {
                strA = "";
            }
            int i16 = picElement.picWidth;
            int i17 = picElement.picHeight;
            for (String str3 : z16 ? ap.e(picElement) : ap.d(picElement)) {
                if (s.d(str3)) {
                    str2 = str3;
                    break;
                }
            }
            if (!new File(strA).exists()) {
                strA = str2;
            }
            if (am.m(strA) != 0) {
                String str4 = ShareDataUtils.f358994a.e().get(picElement.picType);
                if (str4 == null) {
                    str4 = "jpg";
                }
                String str5 = strA + "." + str4;
                if (!new File(str5).exists()) {
                    s.a(new File(strA), new File(str5));
                }
                str = str5;
            } else {
                str = strA;
            }
            ImageShareData imageShareData = new ImageShareData(str, i16, i17, "", "", bizShareData, aIOShareData, null, false, 256, null);
            imageShareData.u(picElement.picSubType);
            g gVar = new g(null, null, null, null, null, null, 0, 127, null);
            gVar.j(picElement.emojiFrom);
            gVar.l(picElement.emojiWebUrl);
            gVar.i(picElement.emojiAd);
            gVar.k(picElement.emojiMall);
            gVar.m(picElement.emojiZplan);
            gVar.n(picElement.picSubSubType);
            gVar.h(picElement.templateID);
            imageShareData.s(gVar);
            String originImageMd5 = picElement.originImageMd5;
            Intrinsics.checkNotNullExpressionValue(originImageMd5, "originImageMd5");
            imageShareData.r(originImageMd5);
            return imageShareData;
        }

        @NotNull
        public final ImageShareData d(@NotNull JSONObject jsonObject) {
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 6)) {
                return (ImageShareData) iPatchRedirector.redirect((short) 6, (Object) this, (Object) jsonObject);
            }
            Intrinsics.checkNotNullParameter(jsonObject, "jsonObject");
            String strOptString = jsonObject.optString("picUrl", "");
            int iOptInt = jsonObject.optInt("width", 0);
            int iOptInt2 = jsonObject.optInt("height", 0);
            String strOptString2 = jsonObject.optString("title", "");
            String strOptString3 = jsonObject.optString("desc", "");
            Intrinsics.checkNotNull(strOptString);
            return new ImageShareData(strOptString, iOptInt, iOptInt2, strOptString2, strOptString3, null, null, null, false, MsgConstant.KRMFILETHUMBSIZE384, null);
        }

        @NotNull
        public final ImageShareData e(@NotNull String filePath, int i16, int i17) {
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 5)) {
                return (ImageShareData) iPatchRedirector.redirect((short) 5, this, filePath, Integer.valueOf(i16), Integer.valueOf(i17));
            }
            Intrinsics.checkNotNullParameter(filePath, "filePath");
            ImageShareData imageShareData = new ImageShareData(filePath, i16, i17);
            imageShareData.u(1);
            return imageShareData;
        }

        @NotNull
        public final ImageShareData f(@NotNull PicElement picElement, @Nullable BizShareData bizShareData) {
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 4)) {
                return (ImageShareData) iPatchRedirector.redirect((short) 4, (Object) this, (Object) picElement, (Object) bizShareData);
            }
            Intrinsics.checkNotNullParameter(picElement, "picElement");
            return c(this, picElement, bizShareData, null, false, 12, null);
        }
    }

    /* JADX INFO: compiled from: P */
    public static final class b implements Parcelable.Creator<ImageShareData> {
        static IPatchRedirector $redirector_;

        public b() {
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 1)) {
                return;
            }
            iPatchRedirector.redirect((short) 1, (Object) this);
        }

        @Override // android.os.Parcelable.Creator
        public ImageShareData createFromParcel(Parcel parcel) {
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 3)) {
                return (ImageShareData) iPatchRedirector.redirect((short) 3, (Object) this, (Object) parcel);
            }
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            return new ImageShareData(parcel.readString(), parcel.readInt(), parcel.readInt(), parcel.readString(), parcel.readString(), parcel.readInt() == 0 ? null : BizShareData.CREATOR.createFromParcel(parcel), parcel.readInt() == 0 ? null : AIOShareData.CREATOR.createFromParcel(parcel), parcel.readInt() != 0 ? QRScanShareData.CREATOR.createFromParcel(parcel) : null, parcel.readInt() != 0);
        }

        @Override // android.os.Parcelable.Creator
        public ImageShareData[] newArray(int i16) {
            IPatchRedirector iPatchRedirector = $redirector_;
            return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 2)) ? new ImageShareData[i16] : (ImageShareData[]) iPatchRedirector.redirect((short) 2, (Object) this, i16);
        }
    }

    static {
        IPatchRedirector redirector = PatchRedirectCenter.getRedirector(37636);
        $redirector_ = redirector;
        if (redirector != null && redirector.hasPatch((short) 56)) {
            redirector.redirect((short) 56);
            return;
        }
        a aVar = new a();
        IPatchRedirector iPatchRedirector = a.$redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 7)) {
            iPatchRedirector.redirect((short) 7, (Object) aVar, (Object) null);
        }
        f359062w = aVar;
        CREATOR = new b();
    }

    public ImageShareData(@NotNull String filePath, int i16, int i17, @Nullable String str, @Nullable String str2, @Nullable BizShareData bizShareData, @Nullable AIOShareData aIOShareData, @Nullable QRScanShareData qRScanShareData, boolean z16) {
        Intrinsics.checkNotNullParameter(filePath, "filePath");
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 1)) {
            iPatchRedirector.redirect((short) 1, this, filePath, Integer.valueOf(i16), Integer.valueOf(i17), str, str2, bizShareData, aIOShareData, qRScanShareData, Boolean.valueOf(z16));
            return;
        }
        this.f359063d = filePath;
        this.f359064e = i16;
        this.f359065f = i17;
        this.f359066h = str;
        this.f359067i = str2;
        this.f359068m = bizShareData;
        this.f359069n = aIOShareData;
        this.f359070o = qRScanShareData;
        this.f359071p = z16;
        this.f359076u = "";
    }

    @Override // com.tencent.mobileqq.sharepanel.share.data.BaseShareData
    @Nullable
    public AIOShareData Q() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 15)) ? this.f359069n : (AIOShareData) iPatchRedirector.redirect((short) 15, (Object) this);
    }

    @Override // com.tencent.mobileqq.sharepanel.share.data.a
    @Nullable
    public Object a(@NotNull String str, @NotNull Continuation<? super FileShareData> continuation) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 40)) {
            return iPatchRedirector.redirect((short) 40, (Object) this, (Object) str, (Object) continuation);
        }
        FileShareData.a aVar = FileShareData.f359038q;
        String filePath = this.f359063d;
        aVar.getClass();
        IPatchRedirector iPatchRedirector2 = FileShareData.a.$redirector_;
        if (iPatchRedirector2 != null && iPatchRedirector2.hasPatch((short) 18)) {
            return (FileShareData) iPatchRedirector2.redirect((short) 18, (Object) aVar, (Object) filePath);
        }
        Intrinsics.checkNotNullParameter(filePath, "filePath");
        FileShareData fileShareData = new FileShareData(filePath);
        fileShareData.f359045n = 0;
        return fileShareData;
    }

    @Override // com.tencent.mobileqq.sharepanel.share.data.IShareData
    @NotNull
    public com.tencent.qqnt.aio.atom.data.s a0() {
        MsgRecord msgRecordC;
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 38)) {
            return (com.tencent.qqnt.aio.atom.data.s) iPatchRedirector.redirect((short) 38, (Object) this);
        }
        AIOShareData aIOShareDataQ = Q();
        if (aIOShareDataQ != null && (msgRecordC = aIOShareDataQ.c()) != null) {
            return this.f359072q ? new m(msgRecordC) : new t(msgRecordC);
        }
        t tVar = new t(this.f359063d);
        tVar.t(i.r(this.f359074s));
        return tVar;
    }

    @Override // com.tencent.mobileqq.sharepanel.share.data.c
    @Nullable
    public Object b(@NotNull String str, @NotNull Continuation<? super TextShareData> continuation) {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 39)) ? TextShareData.a.e(TextShareData.f359121i, GuildMsgElementApiImpl.DESC_ELEMENT_PIC, this, null, 4, null) : iPatchRedirector.redirect((short) 39, (Object) this, (Object) str, (Object) continuation);
    }

    @Nullable
    public final WeakReference<View> c() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 23)) ? this.f359073r : (WeakReference) iPatchRedirector.redirect((short) 23, (Object) this);
    }

    @Nullable
    public String d() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 11)) ? this.f359067i : (String) iPatchRedirector.redirect((short) 11, (Object) this);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 54)) {
            return 0;
        }
        return ((Integer) iPatchRedirector.redirect((short) 54, (Object) this)).intValue();
    }

    @NotNull
    public final String e() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 3)) ? this.f359063d : (String) iPatchRedirector.redirect((short) 3, (Object) this);
    }

    public boolean equals(@Nullable Object obj) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 53)) {
            return ((Boolean) iPatchRedirector.redirect((short) 53, (Object) this, obj)).booleanValue();
        }
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ImageShareData)) {
            return false;
        }
        ImageShareData imageShareData = (ImageShareData) obj;
        return Intrinsics.areEqual(this.f359063d, imageShareData.f359063d) && this.f359064e == imageShareData.f359064e && this.f359065f == imageShareData.f359065f && Intrinsics.areEqual(this.f359066h, imageShareData.f359066h) && Intrinsics.areEqual(this.f359067i, imageShareData.f359067i) && Intrinsics.areEqual(this.f359068m, imageShareData.f359068m) && Intrinsics.areEqual(this.f359069n, imageShareData.f359069n) && Intrinsics.areEqual(this.f359070o, imageShareData.f359070o) && this.f359071p == imageShareData.f359071p;
    }

    @Nullable
    public final Bitmap f() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 31)) ? this.f359077v : (Bitmap) iPatchRedirector.redirect((short) 31, (Object) this);
    }

    @NotNull
    public final String g() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 29)) ? this.f359076u : (String) iPatchRedirector.redirect((short) 29, (Object) this);
    }

    @Override // com.tencent.mobileqq.sharepanel.share.data.IShareData
    @NotNull
    public ShareDataType getDataType() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 37)) ? ShareDataType.IMAGE : (ShareDataType) iPatchRedirector.redirect((short) 37, (Object) this);
    }

    @Nullable
    public String getTitle() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 9)) ? this.f359066h : (String) iPatchRedirector.redirect((short) 9, (Object) this);
    }

    @Nullable
    public final g h() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 27)) ? this.f359075t : (g) iPatchRedirector.redirect((short) 27, (Object) this);
    }

    public int hashCode() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 52)) {
            return ((Integer) iPatchRedirector.redirect((short) 52, (Object) this)).intValue();
        }
        int iHashCode = ((((this.f359063d.hashCode() * 31) + this.f359064e) * 31) + this.f359065f) * 31;
        String str = this.f359066h;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.f359067i;
        int iHashCode3 = (iHashCode2 + (str2 == null ? 0 : str2.hashCode())) * 31;
        BizShareData bizShareData = this.f359068m;
        int iHashCode4 = (iHashCode3 + (bizShareData == null ? 0 : bizShareData.hashCode())) * 31;
        AIOShareData aIOShareData = this.f359069n;
        int iHashCode5 = (iHashCode4 + (aIOShareData == null ? 0 : aIOShareData.hashCode())) * 31;
        QRScanShareData qRScanShareData = this.f359070o;
        return ((iHashCode5 + (qRScanShareData != null ? qRScanShareData.hashCode() : 0)) * 31) + (this.f359071p ? TPErrorType.TP_ERROR_TYPE_SELF_DEV_PLAYER_DECODER_SUBTITLE_STREAM : 1237);
    }

    @Nullable
    public final QRScanShareData i() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 17)) ? this.f359070o : (QRScanShareData) iPatchRedirector.redirect((short) 17, (Object) this);
    }

    public final boolean j() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 19)) ? this.f359071p : ((Boolean) iPatchRedirector.redirect((short) 19, (Object) this)).booleanValue();
    }

    public final int k() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 25)) ? this.f359074s : ((Integer) iPatchRedirector.redirect((short) 25, (Object) this)).intValue();
    }

    @Override // com.tencent.mobileqq.sharepanel.share.data.BaseShareData
    @Nullable
    public BizShareData k0() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 13)) ? this.f359068m : (BizShareData) iPatchRedirector.redirect((short) 13, (Object) this);
    }

    public final void l(@Nullable WeakReference<View> weakReference) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 24)) {
            this.f359073r = weakReference;
        } else {
            iPatchRedirector.redirect((short) 24, (Object) this, (Object) weakReference);
        }
    }

    @Override // com.tencent.mobileqq.sharepanel.share.data.BaseShareData
    public void l0(@Nullable BizShareData bizShareData) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 14)) {
            this.f359068m = bizShareData;
        } else {
            iPatchRedirector.redirect((short) 14, (Object) this, (Object) bizShareData);
        }
    }

    public void m(@Nullable String str) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 12)) {
            this.f359067i = str;
        } else {
            iPatchRedirector.redirect((short) 12, (Object) this, (Object) str);
        }
    }

    public final void n(@NotNull String str) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 4)) {
            iPatchRedirector.redirect((short) 4, (Object) this, (Object) str);
        } else {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.f359063d = str;
        }
    }

    public final void o(boolean z16) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 22)) {
            this.f359072q = z16;
        } else {
            iPatchRedirector.redirect((short) 22, (Object) this, z16);
        }
    }

    public final void q(@Nullable Bitmap bitmap) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 32)) {
            this.f359077v = bitmap;
        } else {
            iPatchRedirector.redirect((short) 32, (Object) this, (Object) bitmap);
        }
    }

    public final void r(@NotNull String str) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 30)) {
            iPatchRedirector.redirect((short) 30, (Object) this, (Object) str);
        } else {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.f359076u = str;
        }
    }

    public final void s(@Nullable g gVar) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 28)) {
            this.f359075t = gVar;
        } else {
            iPatchRedirector.redirect((short) 28, (Object) this, (Object) gVar);
        }
    }

    public final void t(@Nullable QRScanShareData qRScanShareData) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 18)) {
            this.f359070o = qRScanShareData;
        } else {
            iPatchRedirector.redirect((short) 18, (Object) this, (Object) qRScanShareData);
        }
    }

    @NotNull
    public String toString() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 51)) {
            return (String) iPatchRedirector.redirect((short) 51, (Object) this);
        }
        return "ImageShareData(filePath=" + this.f359063d + ", width=" + this.f359064e + ", height=" + this.f359065f + ", title=" + this.f359066h + ", desc=" + this.f359067i + ", bizShareData=" + this.f359068m + ", aioData=" + this.f359069n + ", qrScanData=" + this.f359070o + ", quality=" + this.f359071p + ")";
    }

    public final void u(int i16) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 26)) {
            this.f359074s = i16;
        } else {
            iPatchRedirector.redirect((short) 26, (Object) this, i16);
        }
    }

    public void v(@Nullable String str) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 10)) {
            this.f359066h = str;
        } else {
            iPatchRedirector.redirect((short) 10, (Object) this, (Object) str);
        }
    }

    @Override // android.os.Parcelable
    public void writeToParcel(@NotNull Parcel out, int i16) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 55)) {
            iPatchRedirector.redirect((short) 55, (Object) this, (Object) out, i16);
            return;
        }
        Intrinsics.checkNotNullParameter(out, "out");
        out.writeString(this.f359063d);
        out.writeInt(this.f359064e);
        out.writeInt(this.f359065f);
        out.writeString(this.f359066h);
        out.writeString(this.f359067i);
        BizShareData bizShareData = this.f359068m;
        if (bizShareData == null) {
            out.writeInt(0);
        } else {
            out.writeInt(1);
            bizShareData.writeToParcel(out, i16);
        }
        AIOShareData aIOShareData = this.f359069n;
        if (aIOShareData == null) {
            out.writeInt(0);
        } else {
            out.writeInt(1);
            aIOShareData.writeToParcel(out, i16);
        }
        QRScanShareData qRScanShareData = this.f359070o;
        if (qRScanShareData == null) {
            out.writeInt(0);
        } else {
            out.writeInt(1);
            qRScanShareData.writeToParcel(out, i16);
        }
        out.writeInt(this.f359071p ? 1 : 0);
    }

    public /* synthetic */ ImageShareData(String str, int i16, int i17, String str2, String str3, BizShareData bizShareData, AIOShareData aIOShareData, QRScanShareData qRScanShareData, boolean z16, int i18, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, i16, i17, (i18 & 8) != 0 ? null : str2, (i18 & 16) != 0 ? null : str3, (i18 & 32) != 0 ? null : bizShareData, (i18 & 64) != 0 ? null : aIOShareData, (i18 & 128) != 0 ? null : qRScanShareData, (i18 & 256) != 0 ? false : z16);
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 2)) {
            return;
        }
        iPatchRedirector.redirect((short) 2, this, str, Integer.valueOf(i16), Integer.valueOf(i17), str2, str3, bizShareData, aIOShareData, qRScanShareData, Boolean.valueOf(z16), Integer.valueOf(i18), defaultConstructorMarker);
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ImageShareData(@NotNull String filePath) {
        this(filePath, 0, 0);
        Intrinsics.checkNotNullParameter(filePath, "filePath");
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 33)) {
            return;
        }
        iPatchRedirector.redirect((short) 33, (Object) this, (Object) filePath);
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ImageShareData(@NotNull String filePath, int i16, int i17) {
        this(filePath, i16, i17, null, null, null, null, null, false, h0.CTRL_INDEX, null);
        Intrinsics.checkNotNullParameter(filePath, "filePath");
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 34)) {
            return;
        }
        iPatchRedirector.redirect((short) 34, this, filePath, Integer.valueOf(i16), Integer.valueOf(i17));
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ImageShareData(@NotNull String filePath, @Nullable String str, @Nullable String str2) {
        this(filePath, 0, 0, str, str2, null, null, null, false, 480, null);
        Intrinsics.checkNotNullParameter(filePath, "filePath");
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 35)) {
            return;
        }
        iPatchRedirector.redirect((short) 35, this, filePath, str, str2);
    }

    public ImageShareData(@Nullable Bitmap bitmap) {
        this("");
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 36)) {
            this.f359077v = bitmap;
        } else {
            iPatchRedirector.redirect((short) 36, (Object) this, (Object) bitmap);
        }
    }
}
