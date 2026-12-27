package com.tencent.mobileqq.emoticonview;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import androidx.annotation.Nullable;
import com.tencent.image.URLDrawable;
import com.tencent.libra.request.Option;
import com.tencent.mobileqq.R;
import com.tencent.mobileqq.activity.photo.LocalMediaInfo;
import com.tencent.mobileqq.qfix.redirect.IPatchRedirector;
import com.tencent.mobileqq.qfix.redirect.PatchRedirectCenter;
import com.tencent.mobileqq.transfile.VasExtensionDownloaderConstant;
import com.tencent.qphone.base.util.BaseApplication;
import com.tencent.qphone.base.util.QLog;
import java.net.MalformedURLException;
import java.net.URL;

/* JADX INFO: compiled from: P */
/* JADX INFO: loaded from: classes8.dex */
public class FavoriteEmoticonInfo extends BaseFavoriteEmoticonInfo {
    static IPatchRedirector $redirector_ = null;
    public static final Parcelable.Creator<FavoriteEmoticonInfo> CREATOR;
    public static final String TAG = "FavoriteEmoticonInfo";
    public String actionData;
    public String emojiMd5;
    public int jumpId;
    public String remark;

    static {
        IPatchRedirector redirector = PatchRedirectCenter.getRedirector(33276);
        $redirector_ = redirector;
        if (redirector == null || !redirector.hasPatch((short) 12)) {
            CREATOR = new Parcelable.Creator<FavoriteEmoticonInfo>() { // from class: com.tencent.mobileqq.emoticonview.FavoriteEmoticonInfo.1
                static IPatchRedirector $redirector_;

                {
                    IPatchRedirector iPatchRedirector = $redirector_;
                    if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 1)) {
                        return;
                    }
                    iPatchRedirector.redirect((short) 1, (Object) this);
                }

                /* JADX WARN: Can't rename method to resolve collision */
                @Override // android.os.Parcelable.Creator
                public FavoriteEmoticonInfo createFromParcel(Parcel parcel) {
                    IPatchRedirector iPatchRedirector = $redirector_;
                    return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 2)) ? new FavoriteEmoticonInfo(parcel) : (FavoriteEmoticonInfo) iPatchRedirector.redirect((short) 2, (Object) this, (Object) parcel);
                }

                /* JADX WARN: Can't rename method to resolve collision */
                @Override // android.os.Parcelable.Creator
                public FavoriteEmoticonInfo[] newArray(int i16) {
                    IPatchRedirector iPatchRedirector = $redirector_;
                    return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 3)) ? new FavoriteEmoticonInfo[i16] : (FavoriteEmoticonInfo[]) iPatchRedirector.redirect((short) 3, (Object) this, i16);
                }
            };
        } else {
            redirector.redirect((short) 12);
        }
    }

    public FavoriteEmoticonInfo() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 1)) {
            this.emojiMd5 = "";
        } else {
            iPatchRedirector.redirect((short) 1, (Object) this);
        }
    }

    @Override // com.tencent.mobileqq.emoticonview.BaseFavoriteEmoticonInfo, com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticonview.EmotionPanelData, android.os.Parcelable
    public int describeContents() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 10)) {
            return 0;
        }
        return ((Integer) iPatchRedirector.redirect((short) 10, (Object) this)).intValue();
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo
    public Drawable getBigDrawable(Context context, float f16) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 6)) {
            return (Drawable) iPatchRedirector.redirect((short) 6, this, context, Float.valueOf(f16));
        }
        try {
            URL url = new URL(VasExtensionDownloaderConstant.PROTOCOL_VAS_EXTENSION, VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_DYNAMIC, this.path);
            URLDrawable.URLDrawableOptions uRLDrawableOptionsObtain = URLDrawable.URLDrawableOptions.obtain();
            int i16 = (int) (f16 * 100.0f);
            uRLDrawableOptionsObtain.mRequestHeight = i16;
            uRLDrawableOptionsObtain.mRequestWidth = i16;
            uRLDrawableOptionsObtain.mFailedDrawable = context.getResources().getDrawable(R.drawable.ntb);
            uRLDrawableOptionsObtain.mLoadingDrawable = this.mEmptyDrawable;
            uRLDrawableOptionsObtain.mPlayGifImage = true;
            URLDrawable drawable = URLDrawable.getDrawable(url, uRLDrawableOptionsObtain);
            if (QLog.isColorLevel()) {
                QLog.d(TAG, 2, "d: width = " + drawable.getIntrinsicWidth() + ";height = " + drawable.getIntrinsicHeight() + ";options:width = " + uRLDrawableOptionsObtain.mRequestWidth + ";options:height = " + uRLDrawableOptionsObtain.mRequestHeight);
            }
            return drawable;
        } catch (MalformedURLException e16) {
            e16.printStackTrace();
            return null;
        }
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo
    public Drawable getDrawable(Context context, float f16) {
        Drawable drawable;
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 4)) {
            return (Drawable) iPatchRedirector.redirect((short) 4, this, context, Float.valueOf(f16));
        }
        Drawable colorDrawable = new ColorDrawable();
        try {
            Resources resources = context.getResources();
            colorDrawable = resources.getDrawable(R.drawable.c0i);
            drawable = resources.getDrawable(R.drawable.ntb);
        } catch (Exception e16) {
            if (QLog.isColorLevel()) {
                QLog.e(TAG, 2, e16.getMessage());
            }
            drawable = null;
        } catch (OutOfMemoryError e17) {
            if (QLog.isColorLevel()) {
                QLog.e(TAG, 2, e17.getMessage());
            }
            drawable = null;
        }
        try {
            URL url = new URL(VasExtensionDownloaderConstant.PROTOCOL_VAS_EXTENSION, VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB, this.path);
            LocalMediaInfo localMediaInfo = new LocalMediaInfo();
            localMediaInfo.path = this.path;
            localMediaInfo.thumbWidth = 100;
            localMediaInfo.thumbHeight = 100;
            URLDrawable.URLDrawableOptions uRLDrawableOptionsObtain = URLDrawable.URLDrawableOptions.obtain();
            uRLDrawableOptionsObtain.mLoadingDrawable = colorDrawable;
            uRLDrawableOptionsObtain.mFailedDrawable = drawable;
            uRLDrawableOptionsObtain.mExtraInfo = this;
            if (!TextUtils.isEmpty(this.path)) {
                URLDrawable drawable2 = URLDrawable.getDrawable(url, uRLDrawableOptionsObtain);
                drawable2.setTag(localMediaInfo);
                return drawable2;
            }
            QLog.e(TAG, 1, "FavoriteEmoticonInfo path is null! " + toString());
            return null;
        } catch (MalformedURLException e18) {
            e18.printStackTrace();
            QLog.e(TAG, 1, "FavoriteEmoticonInfo: MalformedURLException", e18);
        }
    }

    @Override // com.tencent.mobileqq.emoticonview.BaseFavoriteEmoticonInfo, com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticon.data.IEmoticonInfo
    public String getName() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 3)) ? this.remark : (String) iPatchRedirector.redirect((short) 3, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticon.data.IEmoticonInfo
    @Nullable
    public Option getOption() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 8)) {
            return (Option) iPatchRedirector.redirect((short) 8, (Object) this);
        }
        return Option.obtain().setLocalPath(this.path).setLoadingDrawable(this.mEmptyDrawable).setFailDrawable(BaseApplication.getContext().getResources().getDrawable(R.drawable.ntb));
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo
    public Drawable getZoomDrawable(Context context, float f16, int i16, int i17) {
        Drawable drawable;
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 5)) {
            return (Drawable) iPatchRedirector.redirect((short) 5, this, context, Float.valueOf(f16), Integer.valueOf(i16), Integer.valueOf(i17));
        }
        Drawable colorDrawable = new ColorDrawable();
        try {
            Resources resources = context.getResources();
            colorDrawable = resources.getDrawable(R.drawable.c0i);
            drawable = resources.getDrawable(R.drawable.ntb);
        } catch (Exception e16) {
            if (QLog.isColorLevel()) {
                QLog.e(TAG, 2, e16.getMessage());
            }
            drawable = null;
        } catch (OutOfMemoryError e17) {
            if (QLog.isColorLevel()) {
                QLog.e(TAG, 2, e17.getMessage());
            }
            drawable = null;
        }
        try {
            URL url = new URL(VasExtensionDownloaderConstant.PROTOCOL_VAS_EXTENSION, VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_THUMB_NEW, this.path);
            LocalMediaInfo localMediaInfo = new LocalMediaInfo();
            localMediaInfo.path = this.path;
            localMediaInfo.thumbWidth = i16;
            localMediaInfo.thumbHeight = i17;
            URLDrawable.URLDrawableOptions uRLDrawableOptionsObtain = URLDrawable.URLDrawableOptions.obtain();
            uRLDrawableOptionsObtain.mLoadingDrawable = colorDrawable;
            uRLDrawableOptionsObtain.mFailedDrawable = drawable;
            uRLDrawableOptionsObtain.mExtraInfo = this;
            if (!TextUtils.isEmpty(this.path)) {
                URLDrawable drawable2 = URLDrawable.getDrawable(url, uRLDrawableOptionsObtain);
                drawable2.setTag(localMediaInfo);
                return drawable2;
            }
            QLog.e(TAG, 1, "getZoomDrawable path is null! " + toString());
            return null;
        } catch (MalformedURLException e18) {
            e18.printStackTrace();
            QLog.e(TAG, 1, "getZoomDrawable: MalformedURLException", e18);
        }
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo
    public String toString() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 9)) ? String.format("FavoriteEmoticonInfo, path %s, url %s", this.path, this.url) : (String) iPatchRedirector.redirect((short) 9, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.BaseFavoriteEmoticonInfo, com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticonview.EmotionPanelData, android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i16) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 11)) {
            iPatchRedirector.redirect((short) 11, (Object) this, (Object) parcel, i16);
            return;
        }
        super.writeToParcel(parcel, i16);
        parcel.writeString(this.actionData);
        parcel.writeInt(this.jumpId);
        parcel.writeString(this.emojiMd5);
        parcel.writeString(this.remark);
    }

    protected FavoriteEmoticonInfo(Parcel parcel) {
        super(parcel);
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 2)) {
            iPatchRedirector.redirect((short) 2, (Object) this, (Object) parcel);
            return;
        }
        this.emojiMd5 = "";
        this.actionData = parcel.readString();
        this.jumpId = parcel.readInt();
        this.emojiMd5 = parcel.readString();
        this.remark = parcel.readString();
    }

    public Drawable getBigDrawable(Context context, float f16, int i16, int i17) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 7)) {
            return (Drawable) iPatchRedirector.redirect((short) 7, this, context, Float.valueOf(f16), Integer.valueOf(i16), Integer.valueOf(i17));
        }
        try {
            URL url = new URL(VasExtensionDownloaderConstant.PROTOCOL_VAS_EXTENSION, VasExtensionDownloaderConstant.BUSINESS_FAVORITE_PANEL_DYNAMIC, this.path);
            URLDrawable.URLDrawableOptions uRLDrawableOptionsObtain = URLDrawable.URLDrawableOptions.obtain();
            uRLDrawableOptionsObtain.mRequestHeight = i16;
            uRLDrawableOptionsObtain.mRequestWidth = i17;
            uRLDrawableOptionsObtain.mFailedDrawable = context.getResources().getDrawable(R.drawable.ntb);
            uRLDrawableOptionsObtain.mLoadingDrawable = this.mEmptyDrawable;
            uRLDrawableOptionsObtain.mPlayGifImage = true;
            uRLDrawableOptionsObtain.mGifRefreshDelay = 0;
            URLDrawable drawable = URLDrawable.getDrawable(url, uRLDrawableOptionsObtain);
            if (QLog.isColorLevel()) {
                QLog.d(TAG, 2, "d: width = " + drawable.getIntrinsicWidth() + ";height = " + drawable.getIntrinsicHeight() + ";options:width = " + uRLDrawableOptionsObtain.mRequestWidth + ";options:height = " + uRLDrawableOptionsObtain.mRequestHeight);
            }
            return drawable;
        } catch (MalformedURLException e16) {
            e16.printStackTrace();
            return null;
        }
    }
}
