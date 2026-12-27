package com.tencent.mobileqq.sharepanel.share;

import android.app.Activity;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;
import com.tencent.mobileqq.qfix.redirect.IPatchRedirector;
import com.tencent.mobileqq.qfix.redirect.PatchRedirectCenter;
import com.tencent.mobileqq.selectmember.ResultRecord;
import com.tencent.mobileqq.sharepanel.launcher.SharePanelParam;
import com.tencent.mobileqq.sharepanel.model.SharePanelContactItem;
import com.tencent.mobileqq.sharepanel.share.data.ShareDataType;
import com.tencent.qphone.base.util.QLog;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import p025mqq.app.Foreground;

/* JADX INFO: compiled from: P */
/* JADX INFO: loaded from: classes8.dex */
public final class j implements i {
    static IPatchRedirector $redirector_;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    @NotNull
    private final WeakReference<FragmentActivity> f359252a;

    /* JADX INFO: compiled from: P */
    public static final class a {
        static IPatchRedirector $redirector_;

        public a(DefaultConstructorMarker defaultConstructorMarker) {
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 1)) {
                iPatchRedirector.redirect((short) 1, (Object) this);
            }
            IPatchRedirector iPatchRedirector2 = $redirector_;
            if (iPatchRedirector2 == null || !iPatchRedirector2.hasPatch((short) 2)) {
                return;
            }
            iPatchRedirector2.redirect((short) 2, (Object) this, (Object) defaultConstructorMarker);
        }
    }

    static {
        IPatchRedirector redirector = PatchRedirectCenter.getRedirector(52819);
        $redirector_ = redirector;
        if (redirector == null || !redirector.hasPatch((short) 3)) {
            new a(null);
        } else {
            redirector.redirect((short) 3);
        }
    }

    public j(@NotNull FragmentActivity activity) {
        Intrinsics.checkNotNullParameter(activity, "activity");
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 1)) {
            this.f359252a = new WeakReference<>(activity);
        } else {
            iPatchRedirector.redirect((short) 1, (Object) this, (Object) activity);
        }
    }

    @Override // com.tencent.mobileqq.sharepanel.share.i
    public void a(@NotNull SharePanelParam sharePanelParam, @NotNull String actionId, @NotNull ShareDataType shareDataType, @Nullable SharePanelContactItem sharePanelContactItem, @Nullable ArrayList<ResultRecord> arrayList, @Nullable Bundle bundle) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 2)) {
            iPatchRedirector.redirect((short) 2, this, sharePanelParam, actionId, shareDataType, sharePanelContactItem, arrayList, bundle);
            return;
        }
        Intrinsics.checkNotNullParameter(sharePanelParam, "sharePanelParam");
        Intrinsics.checkNotNullParameter(actionId, "actionId");
        Intrinsics.checkNotNullParameter(shareDataType, "shareDataType");
        FragmentActivity fragmentActivity = this.f359252a.get();
        if (fragmentActivity == null) {
            QLog.e("ShareHandlerListenerImpl", 1, "handleShare activityRef is null, so use Foreground.getTopActivity");
            Activity topActivity = Foreground.getTopActivity();
            fragmentActivity = topActivity instanceof FragmentActivity ? (FragmentActivity) topActivity : null;
        }
        if (fragmentActivity == null) {
            QLog.e("ShareHandlerListenerImpl", 1, "handleShare activity is null");
            return;
        }
        if (fragmentActivity.isFinishing() || fragmentActivity.isDestroyed()) {
            QLog.e("ShareHandlerListenerImpl", 1, "handleShare activity is invalid");
            return;
        }
        try {
            Fragment fragmentFindFragmentByTag = fragmentActivity.getSupportFragmentManager().findFragmentByTag("com.tencent.mobileqq.sharepanel.share.ShareHandlerFragment");
            FragmentTransaction fragmentTransactionBeginTransaction = fragmentActivity.getSupportFragmentManager().beginTransaction();
            Intrinsics.checkNotNullExpressionValue(fragmentTransactionBeginTransaction, "beginTransaction(...)");
            if (fragmentFindFragmentByTag != null && (fragmentFindFragmentByTag instanceof ShareHandlerFragment)) {
                fragmentTransactionBeginTransaction.remove(fragmentFindFragmentByTag);
            }
            ShareHandlerFragment shareHandlerFragment = new ShareHandlerFragment(sharePanelParam);
            Bundle bundle2 = new Bundle();
            bundle2.putString("actionId", actionId);
            bundle2.putInt("shareDataType", shareDataType.ordinal());
            if (sharePanelContactItem != null) {
                bundle2.putParcelable("contact", sharePanelContactItem);
            }
            if (!(arrayList == null || arrayList.isEmpty())) {
                bundle2.putParcelableArrayList("selectedTargets", arrayList);
            }
            if (bundle != null) {
                bundle2.putBundle("shareHandlerExtra", bundle);
            }
            shareHandlerFragment.setArguments(bundle2);
            fragmentTransactionBeginTransaction.add(shareHandlerFragment, "com.tencent.mobileqq.sharepanel.share.ShareHandlerFragment");
            fragmentTransactionBeginTransaction.commitAllowingStateLoss();
        } catch (Exception e16) {
            QLog.e("ShareHandlerListenerImpl", 1, "handleChannel: ", e16);
        }
    }
}
