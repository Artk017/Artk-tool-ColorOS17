package com.tencent.mobileqq.transfile;

import android.content.ContentUris;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.provider.MediaStore;
import android.text.TextUtils;
import com.qq.taf.jce.HexUtil;
import com.tencent.common.app.AppInterface;
import com.tencent.common.app.business.BaseQQAppInterface;
import com.tencent.image.DownloadParams;
import com.tencent.image.GifDrawable;
import com.tencent.image.JobQueue;
import com.tencent.image.NativeGifFactory;
import com.tencent.image.NativeGifImage;
import com.tencent.image.SafeBitmapFactory;
import com.tencent.image.URLDrawableHandler;
import com.tencent.mobileqq.activity.photo.LocalMediaInfo;
import com.tencent.mobileqq.app.AppConstants;
import com.tencent.mobileqq.app.ThreadManagerV2;
import com.tencent.mobileqq.data.CustomEmotionData;
import com.tencent.mobileqq.emosm.api.IFavroamingDBManagerService;
import com.tencent.mobileqq.emosm.f;
import com.tencent.mobileqq.emosm.favroaming.FavEmoConstant;
import com.tencent.mobileqq.emosm.i;
import com.tencent.mobileqq.emoticon.EmoticonOperateReport;
import com.tencent.mobileqq.emoticon.QQSysAndEmojiResMgr;
import com.tencent.mobileqq.emoticon.api.EmojiManagerServiceConstant;
import com.tencent.mobileqq.emoticon.api.IEmojiManagerService;
import com.tencent.mobileqq.emoticonview.CameraEmoticonInfo;
import com.tencent.mobileqq.emoticonview.FavoriteEmoticonInfo;
import com.tencent.mobileqq.emoticonview.FavoriteLottieEmoticonInfo;
import com.tencent.mobileqq.emoticonview.api.IEmosmService;
import com.tencent.mobileqq.mqsafeedit.MD5;
import com.tencent.mobileqq.qfix.redirect.IPatchRedirector;
import com.tencent.mobileqq.qroute.QRoute;
import com.tencent.mobileqq.unitedconfig_android.api.IUnitedConfigManager;
import com.tencent.mobileqq.util.m;
import com.tencent.mobileqq.utils.BaseImageUtil;
import com.tencent.mobileqq.vas.download.api.IDownloaderFactory;
import com.tencent.mobileqq.vfs.VFSAssistantUtils;
import com.tencent.mobileqq.vip.g;
import com.tencent.qmethod.pandoraex.monitor.ContactsMonitor;
import com.tencent.qphone.base.util.BaseApplication;
import com.tencent.qphone.base.util.QLog;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import org.jetbrains.annotations.Nullable;
import p025mqq.app.AppRuntime;
import p025mqq.app.MobileQQ;
import p025mqq.manager.Manager;

/* JADX INFO: compiled from: P */
/* JADX INFO: loaded from: classes8.dex */
public class VasExtensionDownloader extends AbsDownloader {
    static IPatchRedirector $redirector_ = null;
    public static final String TAG = "VasExtensionDownloader";
    protected MobileQQ application;

    /* JADX INFO: compiled from: P */
    /* JADX INFO: loaded from: classes21.dex */
    public class ThumbGifImage extends NativeGifImage {
        static IPatchRedirector $redirector_;

        public ThumbGifImage(File file, boolean z16, float f16) throws IOException {
            super(file, z16, true, 0, 0, f16);
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 1)) {
                return;
            }
            iPatchRedirector.redirect((short) 1, this, VasExtensionDownloader.this, file, Boolean.valueOf(z16), Float.valueOf(f16));
        }

        @Override // com.tencent.image.NativeGifImage, com.tencent.image.AbstractGifImage
        public void draw(Canvas canvas, Rect rect, Paint paint, boolean z16) {
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 3)) {
                iPatchRedirector.redirect((short) 3, this, canvas, rect, paint, Boolean.valueOf(z16));
                return;
            }
            try {
                super.draw(canvas, rect, paint, z16);
            } catch (Throwable th5) {
                QLog.e(NativeGifImage.TAG, 1, "[ThumbGifImage] draw error! stack=", th5);
            }
        }

        @Override // com.tencent.image.NativeGifImage, com.tencent.image.AbstractGifImage
        protected void executeNewTask() {
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 2)) {
                iPatchRedirector.redirect((short) 2, (Object) this);
            } else if (!i.b() || this.mCurrentFrameIndex < 1) {
                super.executeNewTask();
            }
        }
    }

    public VasExtensionDownloader(MobileQQ mobileQQ) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 1)) {
            this.application = mobileQQ;
        } else {
            iPatchRedirector.redirect((short) 1, (Object) this, (Object) mobileQQ);
        }
    }

    @Nullable
    private Object decodeFileBusinessDrainage(File file) throws FileNotFoundException {
        if (file == null) {
            QLog.e(TAG, 1, "decodeFile commercial drainage send pic f is null");
            return null;
        }
        String absolutePath = file.getAbsolutePath();
        if (QLog.isColorLevel()) {
            QLog.d(TAG, 2, "decodeFile commercial drainage send pic fileName = " + absolutePath);
        }
        FileInputStream fileInputStream = new FileInputStream(absolutePath);
        try {
            Bitmap bitmapDecodeStream = SafeBitmapFactory.decodeStream(new BufferedInputStream(fileInputStream));
            try {
                fileInputStream.close();
            } catch (Exception e16) {
                QLog.e(TAG, 1, "decodeFile commercial drainage send pic decode io close exception e = " + e16.getMessage());
            }
            try {
                Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight(), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmapCreateBitmap);
                Paint paint = new Paint();
                Rect rect = new Rect(0, 0, bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight());
                RectF rectF = new RectF(new Rect(0, 0, bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight()));
                paint.setAntiAlias(true);
                canvas.drawARGB(0, 0, 0, 0);
                paint.setColor(-16777216);
                canvas.drawRoundRect(rectF, 4.0f, 4.0f, paint);
                paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
                canvas.drawBitmap(bitmapDecodeStream, new Rect(0, 0, bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight()), rect, paint);
                return bitmapCreateBitmap;
            } catch (Exception e17) {
                QLog.e(TAG, 1, "decode BUSINESS_COMMERCIAL_DRAINAGE exception e = ", e17);
                return bitmapDecodeStream;
            }
        } catch (Exception e18) {
            QLog.e(TAG, 1, "decodeFile commercial drainage send pic decode exception e = " + e18.getMessage());
            return null;
        }
    }

    @Nullable
    private Object decodeFileBusinessEmoDiy(DownloadParams downloadParams) throws Throwable {
        Bitmap bitmapDecodeByteArray;
        try {
            String file = downloadParams.url.getFile();
            if (f.j(file)) {
                if (QLog.isColorLevel()) {
                    QLog.d(TAG, 2, "decodeFile isGifFile,path=" + file);
                }
                return NativeGifFactory.getNativeGifObject(new File(file), true, true, 0, 0, 0.0f);
            }
            if (QLog.isColorLevel()) {
                QLog.d(TAG, 2, "decodeFile getDecryptFileData,path=" + file);
            }
            byte[] bArrF = f.f(file);
            if (bArrF != null) {
                try {
                    bitmapDecodeByteArray = BitmapFactory.decodeByteArray(bArrF, 0, bArrF.length, null);
                } catch (OutOfMemoryError unused) {
                    QLog.e("emoticon", 1, "decode oom path = " + file);
                    bitmapDecodeByteArray = null;
                }
                if (bitmapDecodeByteArray != null) {
                    return bitmapDecodeByteArray;
                }
                QLog.e(TAG, 2, "decode MARKET File:file error" + file);
                return null;
            }
            return null;
        } catch (FileNotFoundException e16) {
            QLog.e(TAG, 1, "decode MARKET File", e16);
        } catch (IOException e17) {
            QLog.e(TAG, 1, "decode MARKET File", e17);
        } catch (Exception e18) {
            QLog.e(TAG, 1, "decode MARKET File", e18);
        }
    }

    /* JADX WARN: Code duplicated, block: B:75:0x01cd A[Catch: Exception -> 0x01d1, TryCatch #5 {Exception -> 0x01d1, blocks: (B:9:0x003c, B:11:0x0042, B:13:0x0048, B:14:0x0057, B:16:0x005f, B:18:0x0065, B:19:0x007f, B:22:0x00a6, B:37:0x00c2, B:39:0x00df, B:42:0x00e4, B:44:0x00ea, B:45:0x00f0, B:46:0x00f3, B:62:0x0161, B:64:0x016c, B:65:0x0184, B:67:0x019d, B:69:0x01ae, B:71:0x01b8, B:68:0x01a6, B:61:0x015b, B:75:0x01cd, B:76:0x01d0, B:34:0x00bc, B:50:0x0107, B:52:0x0126, B:54:0x012c, B:56:0x0148, B:58:0x0156), top: B:87:0x003c, inners: #1 }] */
    @Nullable
    private Object decodeFileBusinessFavorite(DownloadParams downloadParams, String str) throws Throwable {
        FileInputStream fileInputStream;
        Bitmap bitmapDecodeStream;
        InputStream inputStreamOpenInputStream;
        Object obj = downloadParams.tag;
        if (!(obj instanceof LocalMediaInfo)) {
            QLog.e(TAG, 1, "decode favorite panel thumb error, tag error ,url = " + downloadParams.url);
            return null;
        }
        LocalMediaInfo localMediaInfo = (LocalMediaInfo) obj;
        if (localMediaInfo == null) {
            QLog.e(TAG, 1, "decode favorite panel thumb error, thumbinfo is null ,url = " + downloadParams.url);
            return null;
        }
        String str2 = localMediaInfo.path;
        File file = new File(str2);
        try {
            if (GifDrawable.isGifFile(file)) {
                if (QLog.isColorLevel()) {
                    QLog.d(TAG, 2, "decodeFile isGifFile,path=" + str2);
                }
                return new ThumbGifImage(file, true, downloadParams.mGifRoundCorner);
            }
            if (QLog.isColorLevel()) {
                QLog.d(TAG, 2, "decodeFile is not gifFile,path=" + str2 + ",HARDWARE:" + Build.HARDWARE);
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            SafeBitmapFactory.decodeFile(localMediaInfo.path, options);
            options.inSampleSize = BaseImageUtil.calculateInSampleSize(options, localMediaInfo.thumbWidth, localMediaInfo.thumbHeight);
            options.inJustDecodeBounds = false;
            try {
                fileInputStream = new FileInputStream(file);
                try {
                    try {
                        bitmapDecodeStream = SafeBitmapFactory.decodeStream(new BufferedInputStream(fileInputStream), null, options);
                        fileInputStream.close();
                    } catch (Exception e16) {
                        e = e16;
                        QLog.e(TAG, 2, e, new Object[0]);
                        if (fileInputStream != null) {
                            fileInputStream.close();
                        }
                        bitmapDecodeStream = null;
                    }
                } catch (Throwable th5) {
                    th = th5;
                    if (fileInputStream != null) {
                        fileInputStream.close();
                    }
                    throw th;
                }
            } catch (Exception e17) {
                e = e17;
                fileInputStream = null;
            } catch (Throwable th6) {
                th = th6;
                fileInputStream = null;
                if (fileInputStream != null) {
                    fileInputStream.close();
                }
                throw th;
            }
            if (bitmapDecodeStream == null) {
                QLog.e(TAG, 2, "decode favorite panel thumb bitmap return null,url = " + downloadParams.url);
                m.a aVar = new m.a();
                m.d(str2, options, aVar);
                int i16 = aVar.f381731b;
                if (i16 == 0 && aVar.f381730a != null) {
                    if (QLog.isColorLevel()) {
                        QLog.d(TAG, 2, "decode favorite panel thumb bitmap second time success.");
                    }
                    bitmapDecodeStream = aVar.f381730a;
                }
                QLog.e(TAG, 1, "decode favorite panel thumb bitmap second time failed. result = ", Integer.valueOf(i16));
                return null;
            }
            Bitmap bitmapDecodeStream2 = bitmapDecodeStream;
            if (bitmapDecodeStream2 == null) {
                try {
                    Cursor cursorQuery = ContactsMonitor.query(BaseApplication.getContext().getContentResolver(), MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new String[]{"_id"}, "_data=?", new String[]{str2}, null);
                    if (cursorQuery != null && cursorQuery.moveToFirst() && (inputStreamOpenInputStream = BaseApplication.getContext().getContentResolver().openInputStream(ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cursorQuery.getLong(cursorQuery.getColumnIndexOrThrow("_id"))))) != null) {
                        bitmapDecodeStream2 = SafeBitmapFactory.decodeStream(new BufferedInputStream(inputStreamOpenInputStream), null, options);
                        inputStreamOpenInputStream.close();
                    }
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                } catch (Exception e18) {
                    QLog.e(TAG, 1, "decodeFile decodeFileBusinessDrainage exception", e18);
                }
            }
            if (VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB_NEW.equals(str)) {
                return zoomBitmap(bitmapDecodeStream2, ((IUnitedConfigManager) QRoute.api(IUnitedConfigManager.class)).isSwitchOn("SWITCH_ID_ZOOM_BITMAP_WITH_ORIGIN_RATE", true), localMediaInfo.thumbWidth, localMediaInfo.thumbHeight);
            }
            int width = bitmapDecodeStream2.getWidth();
            int height = bitmapDecodeStream2.getHeight();
            Rect rect = new Rect();
            int i17 = localMediaInfo.thumbWidth;
            RectF rectF = new RectF(0.0f, 0.0f, i17, i17);
            if (width > height) {
                int i18 = (width - height) / 2;
                rect.set(i18, 0, i18 + height, height + 0);
            } else {
                int i19 = (height - width) / 2;
                rect.set(0, i19, width + 0, width + i19);
            }
            int i26 = localMediaInfo.thumbWidth;
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i26, i26, Bitmap.Config.ARGB_8888);
            if (bitmapCreateBitmap == null) {
                return bitmapDecodeStream2;
            }
            new Canvas(bitmapCreateBitmap).drawBitmap(bitmapDecodeStream2, rect, rectF, new Paint(6));
            bitmapDecodeStream2.recycle();
            return bitmapCreateBitmap;
        } catch (Exception e19) {
            QLog.e(TAG, 2, "decode favorite panel thumb bitmap exception,url = " + downloadParams.url, e19);
            return null;
        }
    }

    private Object decodeFileBusinessFontBubble(File file, DownloadParams downloadParams) {
        if (GifDrawable.isGifFile(file)) {
            return NativeGifFactory.getNativeGifObject(file, false, false, downloadParams.reqWidth, downloadParams.reqHeight, 0.0f);
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        int i16 = this.application.getResources().getDisplayMetrics().densityDpi;
        options.inTargetDensity = i16;
        options.inDensity = Math.max(i16, 320);
        return m.c(file.getAbsolutePath(), options);
    }

    @Nullable
    private Object decodeFileBusinessRedPacketPic(File file) throws FileNotFoundException {
        if (file == null) {
            QLog.e(TAG, 1, "decodeFile redpacket send pic f is null");
            return null;
        }
        String absolutePath = file.getAbsolutePath();
        if (QLog.isColorLevel()) {
            QLog.d(TAG, 2, "decodeFile redpacket send pic fileName = " + absolutePath);
        }
        FileInputStream fileInputStream = new FileInputStream(absolutePath);
        try {
            Bitmap bitmapDecodeStream = SafeBitmapFactory.decodeStream(new BufferedInputStream(fileInputStream));
            try {
                fileInputStream.close();
            } catch (Exception e16) {
                QLog.e(TAG, 1, "decodeFile redpacket send pic decode io close exception e = " + e16.getMessage());
            }
            return bitmapDecodeStream;
        } catch (Exception e17) {
            QLog.e(TAG, 1, "decodeFile redpacket send pic decode exception e = " + e17.getMessage());
            return null;
        }
    }

    @Nullable
    private Object decodeFileBusinessResImg(DownloadParams downloadParams) {
        String file = downloadParams.url.getFile();
        if (file.startsWith("/")) {
            file = file.substring(1, file.length());
        }
        if (TextUtils.isEmpty(file)) {
            QLog.e(TAG, 1, "decodeFile res is null ");
            return null;
        }
        try {
            return BitmapFactory.decodeResource(BaseApplication.getContext().getResources(), Integer.valueOf(file).intValue());
        } catch (Resources.NotFoundException unused) {
            QLog.e(TAG, 1, "decodeFile res not fontexcetpion ;res = " + file);
            return null;
        } catch (NumberFormatException unused2) {
            QLog.e(TAG, 1, "decodeFile resid number exception res = " + file);
            return null;
        } catch (OutOfMemoryError unused3) {
            QLog.e(TAG, 1, "decodeFile res OutOfMemoryError ;res = " + file);
            return null;
        }
    }

    @Nullable
    private Object decodeFileSiteImage(File file, String str) throws FileNotFoundException {
        if (file == null) {
            QLog.e(TAG, 1, "decodeFile comic_ip_site send pic f is null");
            return null;
        }
        String absolutePath = file.getAbsolutePath();
        if (QLog.isColorLevel()) {
            QLog.d(TAG, 2, "decodeFile comic_ip_site send pic fileName = " + absolutePath);
        }
        FileInputStream fileInputStream = new FileInputStream(absolutePath);
        try {
            Bitmap bitmapDecodeStream = SafeBitmapFactory.decodeStream(new BufferedInputStream(fileInputStream));
            try {
                fileInputStream.close();
            } catch (Exception e16) {
                QLog.e(TAG, 1, "decodeFile comic_ip_site send pic decode io close exception e = " + e16.getMessage());
            }
            if (VasExtensionDownloaderConstant.COMIC_IP_SITE_ROUND_IMAGE.equals(str)) {
                return toRoundBitmap(bitmapDecodeStream);
            }
            return VasExtensionDownloaderConstant.COMIC_IPSITE_GAME_IMAGE.equals(str) ? toRoundBitmap(bitmapDecodeStream, true) : bitmapDecodeStream;
        } catch (Exception e17) {
            QLog.e(TAG, 1, "decodeFile ccomic_ip_site send pic decode exception e = " + e17.getMessage());
            return null;
        }
    }

    @Nullable
    private File downloadCameraThumb(DownloadParams downloadParams, String str, String str2) throws MalformedURLException {
        String str3;
        File localFile = getLocalFile(str2);
        if (localFile != null) {
            return localFile;
        }
        Object obj = downloadParams.mExtraInfo;
        if (obj instanceof CameraEmoticonInfo) {
            str3 = ((CameraEmoticonInfo) obj).url;
            if (QLog.isColorLevel()) {
                QLog.i(TAG, 2, String.format("File path %s is not exits, now need download %s", str2, str3));
            }
        } else {
            str2 = null;
            str3 = null;
        }
        return realDownloadFile(downloadParams, str, str3, str2);
    }

    @Nullable
    private File downloadDynamicImage(DownloadParams downloadParams, String str, String str2) throws MalformedURLException {
        String str3;
        File localFile = getLocalFile(str2);
        if (localFile != null) {
            return localFile;
        }
        Object obj = downloadParams.mExtraInfo;
        if (obj instanceof FavoriteEmoticonInfo) {
            str3 = ((FavoriteEmoticonInfo) obj).url;
            if (QLog.isColorLevel()) {
                QLog.i(TAG, 2, String.format("File path %s is not exits, now need download %s", str2, str3));
            }
        } else if (obj instanceof CameraEmoticonInfo) {
            str3 = ((CameraEmoticonInfo) obj).url;
            if (QLog.isColorLevel()) {
                QLog.i(TAG, 2, String.format("File path %s is not exits, now need download %s", str2, str3));
            }
        } else {
            if (!(obj instanceof String)) {
                QLog.e(TAG, 1, "[downloadDynamicImage] failed. epId=", str2);
                return null;
            }
            str3 = (String) obj;
            if (QLog.isColorLevel()) {
                QLog.i(TAG, 2, String.format("File path %s is not exits, now need download %s", str2, str3));
            }
        }
        return realDownloadFile(downloadParams, str, str3, str2);
    }

    @Nullable
    private File downloadFavoriteImage(DownloadParams downloadParams, String str, String str2) throws MalformedURLException {
        String str3;
        File localFile = getLocalFile(str2);
        if (localFile != null) {
            return localFile;
        }
        Object obj = downloadParams.mExtraInfo;
        if (obj instanceof FavoriteEmoticonInfo) {
            str3 = ((FavoriteEmoticonInfo) obj).url;
            if (QLog.isColorLevel()) {
                QLog.i(TAG, 2, String.format("File path %s is not exits, now need download %s", str2, str3));
            }
        } else {
            str2 = null;
            str3 = null;
        }
        return realDownloadFile(downloadParams, str, str3, str2);
    }

    private File downloadFile(String str, DownloadParams downloadParams) {
        URL url = downloadParams.url;
        if (url != null && !TextUtils.isEmpty(url.getFile())) {
            String file = downloadParams.url.getFile();
            if (file.startsWith("/")) {
                file = file.substring(1, file.length());
            }
            String md5 = MD5.toMD5(file);
            StringBuilder sb5 = new StringBuilder();
            String str2 = File.separator;
            sb5.append(str2);
            sb5.append(TextUtils.isEmpty(md5) ? "null" : md5.substring(0, 2));
            String sDKPrivatePath = VFSAssistantUtils.getSDKPrivatePath(AppConstants.SDCARD_PATH + str + sb5.toString() + str2 + md5);
            if (QLog.isColorLevel()) {
                QLog.d(TAG, 2, str + " save local filePath: " + sDKPrivatePath);
            }
            File file2 = new File(sDKPrivatePath);
            if (file2.exists()) {
                return file2;
            }
            g gVar = new g(file, file2);
            gVar.f390780z = EmojiManagerServiceConstant.EMOTION_DOWNLOAD_TIMEOUT;
            if (((IDownloaderFactory) QRoute.api(IDownloaderFactory.class)).download(gVar, MobileQQ.sMobileQQ.waitAppRuntime(null)) == 0) {
                return file2;
            }
        }
        return null;
    }

    @Nullable
    private File downloadFromEmoticonTab(DownloadParams downloadParams, String str, String str2) throws MalformedURLException {
        String strE;
        String str3 = null;
        if (downloadParams.mExtraInfo == null || str2 == null) {
            return null;
        }
        if (str2.startsWith("/")) {
            str2 = str2.substring(1, str2.length());
        }
        String[] strArrSplit = str2.split("_");
        String str4 = strArrSplit[0];
        Boolean bool = (Boolean) downloadParams.mExtraInfo;
        boolean zBooleanValue = Boolean.valueOf(strArrSplit[1]).booleanValue();
        if (QLog.isColorLevel()) {
            QLog.d(TAG, 2, "downloadImage, completed = " + zBooleanValue + ", epId = " + str4);
        }
        String strD = zBooleanValue ? f.d(3, str4) : f.d(4, str4);
        File file = new File(strD);
        try {
            if (file.exists()) {
                return file;
            }
            if (zBooleanValue) {
                strE = !bool.booleanValue() ? f.e(3, str4) : f.e(17, str4);
            } else {
                strE = !bool.booleanValue() ? f.e(4, str4) : f.e(18, str4);
            }
            str3 = strE;
            return realDownloadFile(downloadParams, str, str3, strD);
        } catch (OutOfMemoryError unused) {
            if (QLog.isColorLevel()) {
                QLog.w("EmoticonTabAdapter", 2, "getTabDrawable OOM return null");
            }
        }
    }

    @Nullable
    private File downloadRedpacketImage() {
        AppInterface appInterface;
        try {
            appInterface = (AppInterface) this.application.getAppRuntime(MobileQQ.sMobileQQ.waitAppRuntime(null).getAccount());
        } catch (Throwable th5) {
            QLog.d(TAG, 2, "exception:" + th5.getMessage());
            appInterface = null;
        }
        if (appInterface == null || !(appInterface instanceof BaseQQAppInterface)) {
            QLog.e(TAG, 2, "downloadImage redpacket send img app ==null or app not instanceof qqapp");
            return null;
        }
        Manager individualRedPacketManager = ((IEmosmService) QRoute.api(IEmosmService.class)).getIndividualRedPacketManager(appInterface);
        if (individualRedPacketManager != null) {
            String sendCombineImg = ((IEmosmService) QRoute.api(IEmosmService.class)).getSendCombineImg(individualRedPacketManager);
            if (QLog.isColorLevel()) {
                QLog.d(TAG, 2, "downloadImage redpacket send img filename = " + sendCombineImg);
            }
            if (!TextUtils.isEmpty(sendCombineImg)) {
                return new File(sendCombineImg);
            }
        }
        return null;
    }

    @Nullable
    private File downloadSiteImage(DownloadParams downloadParams, String str, String str2) {
        URL url = downloadParams.url;
        if (url != null && !TextUtils.isEmpty(url.getFile())) {
            String[] strArrSplit = str2.split("_");
            String str3 = strArrSplit[1];
            String strSubstring = strArrSplit[0].substring(1);
            int i16 = VasExtensionDownloaderConstant.BUSINESS_COMMERCIAL_DRAINAGE.equals(str) ? 22 : 23;
            f.f232219a = "ipsite_" + MD5.toMD5(downloadParams.url.getFile()) + ".png";
            String strD = f.d(i16, str3);
            if (QLog.isColorLevel()) {
                QLog.d(TAG, 2, "emotion save local filePath: " + strD);
            }
            File file = new File(strD);
            if (file.exists()) {
                return file;
            }
            g gVar = new g(strSubstring, file);
            gVar.f390780z = EmojiManagerServiceConstant.EMOTION_DOWNLOAD_TIMEOUT;
            if (((IDownloaderFactory) QRoute.api(IDownloaderFactory.class)).download(gVar, MobileQQ.sMobileQQ.waitAppRuntime(null)) == 0) {
                return file;
            }
        }
        return null;
    }

    private File getLocalFile(String str) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        File file = new File(str);
        if (file.exists()) {
            return file;
        }
        return null;
    }

    private File realDownloadFile(DownloadParams downloadParams, String str, String str2, String str3) throws MalformedURLException {
        if (str2 != null) {
            if (!VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB.equals(str) && !VasExtensionDownloaderConstant.BUSINESS_CAMERA_EMO_PANEL_THUMB.equals(str) && !VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB_NEW.equals(str)) {
                downloadParams.url = new URL(str2);
            }
            if (QLog.isColorLevel()) {
                QLog.d(TAG, 2, "downloadImage : " + str2 + " -> " + str3);
            }
            File file = new File(str3);
            g gVar = new g(str2, file);
            gVar.f390780z = EmojiManagerServiceConstant.EMOTION_DOWNLOAD_TIMEOUT;
            int iDownload = ((IDownloaderFactory) QRoute.api(IDownloaderFactory.class)).download(gVar, MobileQQ.sMobileQQ.waitAppRuntime(null));
            reportFavoriteDownloadStatus(str, iDownload);
            if (iDownload == 0) {
                if ((downloadParams.mExtraInfo instanceof FavoriteEmoticonInfo) && (VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB.equals(str) || VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB_NEW.equals(str))) {
                    updateFavEmoticonInDB((FavoriteEmoticonInfo) downloadParams.mExtraInfo);
                }
                if (QLog.isColorLevel()) {
                    QLog.i(TAG, 2, "download sucessful " + str2 + " to path " + str3);
                }
                return file;
            }
        } else {
            Object obj = downloadParams.mExtraInfo;
            if (obj instanceof FavoriteLottieEmoticonInfo) {
                String str4 = ((FavoriteLottieEmoticonInfo) obj).resID;
                try {
                    QQSysAndEmojiResMgr.getInstance().getResImpl(1).addReloadDrawable(Integer.parseInt(str4));
                } catch (Throwable th5) {
                    QLog.e(TAG, 1, "[realDownloadFile] download fav lottie error. resId=", str4, ", stack=", QLog.getStackTraceString(th5));
                }
            }
        }
        return null;
    }

    private void reportFavoriteDownloadStatus(String str, int i16) {
        if (VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_DYNAMIC.equals(str) || VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB.equals(str) || VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB_NEW.equals(str)) {
            EmoticonOperateReport.reportEmoticonOperateMonitorGetStatus(String.valueOf(i16), 6);
        }
    }

    private Bitmap toRoundBitmap(Bitmap bitmap, boolean z16) {
        float f16;
        float f17;
        float f18;
        float f19;
        if (bitmap == null || this.application == null) {
            return null;
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width <= height) {
            f17 = width / 2;
            f18 = width;
            f19 = 0.0f;
            f16 = f18;
        } else {
            float f26 = (width - height) / 2;
            float f27 = height;
            f16 = width - f26;
            width = height;
            f17 = height / 2;
            f18 = f27;
            f19 = f26;
        }
        if (z16) {
            f17 = 0.5f + (this.application.getResources().getDisplayMetrics().density * 5.0f);
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(width, width, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint = new Paint();
        Rect rect = new Rect((int) f19, (int) 0.0f, (int) f16, (int) f18);
        Rect rect2 = new Rect((int) 0.0f, (int) 0.0f, (int) f18, (int) f18);
        RectF rectF = new RectF(rect2);
        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(-12434878);
        canvas.drawRoundRect(rectF, f17, f17, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect2, paint);
        return bitmapCreateBitmap;
    }

    @Override // com.tencent.image.ProtocolDownloader.Adapter, com.tencent.image.ProtocolDownloader
    public Object decodeFile(File file, DownloadParams downloadParams, URLDrawableHandler uRLDrawableHandler) throws Exception {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 4)) {
            return iPatchRedirector.redirect((short) 4, this, file, downloadParams, uRLDrawableHandler);
        }
        if (downloadParams == null || downloadParams.url == null) {
            return null;
        }
        if (QLog.isDevelopLevel()) {
            QLog.d(TAG, 4, "decodeFile, url = " + downloadParams.url);
        }
        String host = downloadParams.url.getHost();
        if (VasExtensionDownloaderConstant.BUSINESS_RESOURCE_IMG.equals(host)) {
            return decodeFileBusinessResImg(downloadParams);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_EMOTICON_DIY.equals(host)) {
            return decodeFileBusinessEmoDiy(downloadParams);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_REDPACKET_SEND_PIC.equals(host)) {
            return decodeFileBusinessRedPacketPic(file);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB.equals(host) || VasExtensionDownloaderConstant.BUSINESS_CAMERA_EMO_PANEL_THUMB.equals(host) || VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB_NEW.equals(host)) {
            return decodeFileBusinessFavorite(downloadParams, host);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_COMMERCIAL_DRAINAGE.equals(host)) {
            return decodeFileBusinessDrainage(file);
        }
        if (VasExtensionDownloaderConstant.COMIC_IP_SITE_ROUND_IMAGE.equals(host) || VasExtensionDownloaderConstant.COMIC_IPSITE_GAME_IMAGE.equals(host)) {
            return decodeFileSiteImage(file, host);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_FONT_BUBBLE.equals(host)) {
            return decodeFileBusinessFontBubble(file, downloadParams);
        }
        return null;
    }

    @Override // com.tencent.mobileqq.transfile.AbsDownloader
    public File downloadImage(OutputStream outputStream, DownloadParams downloadParams, URLDrawableHandler uRLDrawableHandler) throws Exception {
        URL url;
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 3)) {
            return (File) iPatchRedirector.redirect((short) 3, this, outputStream, downloadParams, uRLDrawableHandler);
        }
        if (downloadParams == null || (url = downloadParams.url) == null) {
            return null;
        }
        String host = url.getHost();
        String file = downloadParams.url.getFile();
        if (QLog.isDevelopLevel()) {
            QLog.d(TAG, 4, "downloadImage, host = " + host + ", epId = " + file);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_EMOTICON_TAB.equals(host)) {
            return downloadFromEmoticonTab(downloadParams, host, file);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_DYNAMIC.equals(host) || VasExtensionDownloaderConstant.BUSINESS_CAMERA_EMO_PANEL_DYNAMIC.equals(host)) {
            return downloadDynamicImage(downloadParams, host, file);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB.equals(host) || VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB_NEW.equals(host)) {
            return downloadFavoriteImage(downloadParams, host, file);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_CAMERA_EMO_PANEL_THUMB.equals(host)) {
            return downloadCameraThumb(downloadParams, host, file);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_RESOURCE_IMG.equals(host)) {
            return null;
        }
        if (VasExtensionDownloaderConstant.BUSINESS_EMOTICON_DIY.equals(host)) {
            return new File(AppConstants.SDCARD_PATH);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_REDPACKET_SEND_PIC.equals(host)) {
            return downloadRedpacketImage();
        }
        if (VasExtensionDownloaderConstant.BUSINESS_COMMERCIAL_DRAINAGE.equals(host) || VasExtensionDownloaderConstant.IP_SITE_IMAGE.equals(host)) {
            return downloadSiteImage(downloadParams, host, file);
        }
        if (VasExtensionDownloaderConstant.COMIC_IP_SITE_ROUND_IMAGE.equals(host) || VasExtensionDownloaderConstant.COMIC_IPSITE_GAME_IMAGE.equals(host)) {
            return downloadFile(".comicIPSite", downloadParams);
        }
        if (VasExtensionDownloaderConstant.BUSINESS_FONT_BUBBLE.equals(host)) {
            return downloadFile(".fontbubble", downloadParams);
        }
        return null;
    }

    @Override // com.tencent.image.ProtocolDownloader.Adapter, com.tencent.image.ProtocolDownloader
    public JobQueue getQueue(URL url) {
        IEmojiManagerService iEmojiManagerService;
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 2)) {
            return (JobQueue) iPatchRedirector.redirect((short) 2, (Object) this, (Object) url);
        }
        try {
            iEmojiManagerService = (IEmojiManagerService) ((BaseQQAppInterface) MobileQQ.sMobileQQ.getAppRuntime(MobileQQ.sMobileQQ.waitAppRuntime(null).getAccount())).getRuntimeService(IEmojiManagerService.class);
        } catch (Throwable unused) {
            iEmojiManagerService = null;
        }
        if (iEmojiManagerService != null) {
            return iEmojiManagerService.getEmoQueue();
        }
        return null;
    }

    public void updateFavEmoticonInDB(FavoriteEmoticonInfo favoriteEmoticonInfo) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 7)) {
            iPatchRedirector.redirect((short) 7, (Object) this, (Object) favoriteEmoticonInfo);
        } else {
            if (favoriteEmoticonInfo == null) {
                return;
            }
            ThreadManagerV2.post(new Runnable(favoriteEmoticonInfo) { // from class: com.tencent.mobileqq.transfile.VasExtensionDownloader.1
                static IPatchRedirector $redirector_;
                final /* synthetic */ FavoriteEmoticonInfo val$info;

                {
                    this.val$info = favoriteEmoticonInfo;
                    IPatchRedirector iPatchRedirector2 = $redirector_;
                    if (iPatchRedirector2 == null || !iPatchRedirector2.hasPatch((short) 1)) {
                        return;
                    }
                    iPatchRedirector2.redirect((short) 1, (Object) this, (Object) VasExtensionDownloader.this, (Object) favoriteEmoticonInfo);
                }

                @Override // java.lang.Runnable
                public void run() {
                    IFavroamingDBManagerService iFavroamingDBManagerService;
                    CustomEmotionData emotionDataByUrl;
                    IPatchRedirector iPatchRedirector2 = $redirector_;
                    if (iPatchRedirector2 != null && iPatchRedirector2.hasPatch((short) 2)) {
                        iPatchRedirector2.redirect((short) 2, (Object) this);
                        return;
                    }
                    AppRuntime appRuntimeWaitAppRuntime = MobileQQ.sMobileQQ.waitAppRuntime(null);
                    if ((appRuntimeWaitAppRuntime instanceof AppInterface) && (emotionDataByUrl = (iFavroamingDBManagerService = (IFavroamingDBManagerService) appRuntimeWaitAppRuntime.getRuntimeService(IFavroamingDBManagerService.class, "")).getEmotionDataByUrl(this.val$info.url)) != null && new File(this.val$info.path).exists()) {
                        if (FavEmoConstant.ROAMING_TYPE_PANEL.equals(emotionDataByUrl.RomaingType)) {
                            emotionDataByUrl.RomaingType = "isUpdate";
                        } else if ("overflow".equals(emotionDataByUrl.RomaingType)) {
                            emotionDataByUrl.RomaingType = FavEmoConstant.ROAMING_TYPE_OVERFLOW_DOWNLOADED;
                        }
                        if (QLog.isColorLevel()) {
                            QLog.i(VasExtensionDownloader.TAG, 2, "update CustomEmotionData romaing type  isUpdate, path: " + this.val$info.path);
                        }
                        if (TextUtils.isEmpty(emotionDataByUrl.md5) && !TextUtils.isEmpty(emotionDataByUrl.emoPath)) {
                            emotionDataByUrl.md5 = HexUtil.bytes2HexStr(MD5.getFileMd5(emotionDataByUrl.emoPath));
                            if (QLog.isColorLevel()) {
                                QLog.i(VasExtensionDownloader.TAG, 2, "update CustomEmotionData md5 , path: " + this.val$info.path);
                            }
                        }
                        if ("needDel".equals(emotionDataByUrl.RomaingType)) {
                            return;
                        }
                        iFavroamingDBManagerService.updateCustomEmotion(emotionDataByUrl);
                    }
                }
            }, 5, null, false);
        }
    }

    @Override // com.tencent.mobileqq.transfile.AbsDownloader
    public boolean useDiskCache() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 6)) {
            return false;
        }
        return ((Boolean) iPatchRedirector.redirect((short) 6, (Object) this)).booleanValue();
    }

    public Bitmap zoomBitmap(Bitmap bitmap, boolean z16, int i16, int i17) {
        float f16;
        float f17;
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 5)) {
            return (Bitmap) iPatchRedirector.redirect((short) 5, this, bitmap, Boolean.valueOf(z16), Integer.valueOf(i16), Integer.valueOf(i17));
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width > height) {
            f16 = i16;
            f17 = width;
        } else {
            f16 = i17;
            f17 = height;
        }
        float f18 = f16 / f17;
        Matrix matrix = new Matrix();
        matrix.postScale(f18, f18);
        Bitmap.Config config = bitmap.getConfig();
        if (config == null) {
            config = Bitmap.Config.ARGB_8888;
        }
        Bitmap bitmapCreateBitmap = z16 ? Bitmap.createBitmap((int) (width * f18), (int) (height * f18), config) : Bitmap.createBitmap(i16, i17, config);
        new Canvas(bitmapCreateBitmap).drawBitmap(bitmap, matrix, null);
        if (!bitmap.isRecycled()) {
            bitmap.recycle();
        }
        return bitmapCreateBitmap;
    }

    private Bitmap toRoundBitmap(Bitmap bitmap) {
        return toRoundBitmap(bitmap, false);
    }
}
