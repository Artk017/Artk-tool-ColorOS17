package com.tencent.mobileqq.emoticonview;

import android.graphics.drawable.ColorDrawable;
import android.os.Parcel;
import com.tencent.mobileqq.qfix.redirect.IPatchRedirector;

/* JADX INFO: compiled from: P */
/* JADX INFO: loaded from: classes8.dex */
public abstract class BaseFavoriteEmoticonInfo extends EmoticonInfo implements IFavoriteEmoticonInfo {
    static IPatchRedirector $redirector_ = null;
    private static final String TAG = "BaseFavoriteEmoticonInfo";
    public String eId;
    protected ColorDrawable mEmptyDrawable;
    public String path;
    public String resID;
    public String roamingType;
    public String url;

    public BaseFavoriteEmoticonInfo() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 1)) {
            iPatchRedirector.redirect((short) 1, (Object) this);
        } else {
            this.mEmptyDrawable = new ColorDrawable();
            this.longClickAction = EmoticonInfo.SHOW_FAV_MENU_ACTION;
        }
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticonview.EmotionPanelData, android.os.Parcelable
    public int describeContents() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 4)) {
            return 0;
        }
        return ((Integer) iPatchRedirector.redirect((short) 4, (Object) this)).intValue();
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public String getAction() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 15)) ? this.action : (String) iPatchRedirector.redirect((short) 15, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticon.data.IEmoticonInfo
    public String getBigImagePath() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 19)) ? getPath() : (String) iPatchRedirector.redirect((short) 19, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticon.data.IEmoticonInfo
    public String getBigImageURL() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 21)) ? this.url : (String) iPatchRedirector.redirect((short) 21, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public String getEid() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 10)) ? this.eId : (String) iPatchRedirector.redirect((short) 10, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public int getEmoId() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 14)) ? this.emoId : ((Integer) iPatchRedirector.redirect((short) 14, (Object) this)).intValue();
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public int getEmoType() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 7)) {
            return 0;
        }
        return ((Integer) iPatchRedirector.redirect((short) 7, (Object) this)).intValue();
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticon.data.IEmoticonInfo
    public int getEmoticonType() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 16)) ? this.type : ((Integer) iPatchRedirector.redirect((short) 16, (Object) this)).intValue();
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticon.data.IEmoticonInfo
    public String getName() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 17)) ? "" : (String) iPatchRedirector.redirect((short) 17, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public String getPath() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 9)) ? this.path : (String) iPatchRedirector.redirect((short) 9, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public String getResID() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 12)) ? this.resID : (String) iPatchRedirector.redirect((short) 12, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public String getRoamingType() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 8)) ? this.roamingType : (String) iPatchRedirector.redirect((short) 8, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticon.data.IEmoticonInfo
    public String getThumbImagePath() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 18)) ? getPath() : (String) iPatchRedirector.redirect((short) 18, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticon.data.IEmoticonInfo
    public String getThumbURL() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 20)) ? getBigImageURL() : (String) iPatchRedirector.redirect((short) 20, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public int getType() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 22)) ? this.type : ((Integer) iPatchRedirector.redirect((short) 22, (Object) this)).intValue();
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public String getUrl() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 11)) ? this.url : (String) iPatchRedirector.redirect((short) 11, (Object) this);
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public boolean isChecked() {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 5)) ? this.isChecked : ((Boolean) iPatchRedirector.redirect((short) 5, (Object) this)).booleanValue();
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public void setIsChecked(boolean z16) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 6)) {
            this.isChecked = z16;
        } else {
            iPatchRedirector.redirect((short) 6, (Object) this, z16);
        }
    }

    @Override // com.tencent.mobileqq.emoticonview.IFavoriteEmoticonInfo
    public void setPath(String str) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 13)) {
            this.path = str;
        } else {
            iPatchRedirector.redirect((short) 13, (Object) this, (Object) str);
        }
    }

    @Override // com.tencent.mobileqq.emoticonview.EmoticonInfo, com.tencent.mobileqq.emoticonview.EmotionPanelData, android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i16) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 3)) {
            iPatchRedirector.redirect((short) 3, (Object) this, (Object) parcel, i16);
            return;
        }
        super.writeToParcel(parcel, i16);
        parcel.writeString(this.eId);
        parcel.writeString(this.path);
        parcel.writeString(this.url);
        parcel.writeString(this.resID);
        parcel.writeString(this.roamingType);
    }

    protected BaseFavoriteEmoticonInfo(Parcel parcel) {
        super(parcel);
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 2)) {
            iPatchRedirector.redirect((short) 2, (Object) this, (Object) parcel);
            return;
        }
        this.mEmptyDrawable = new ColorDrawable();
        this.eId = parcel.readString();
        this.path = parcel.readString();
        this.url = parcel.readString();
        this.resID = parcel.readString();
        this.roamingType = parcel.readString();
    }
}
