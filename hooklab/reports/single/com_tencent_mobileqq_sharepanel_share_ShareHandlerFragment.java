package com.tencent.mobileqq.sharepanel.share;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwnerKt;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import com.tencent.mobileqq.activity.recent.MsgSummary;
import com.tencent.mobileqq.app.QBaseFragment;
import com.tencent.mobileqq.app.ThreadManagerV2;
import com.tencent.mobileqq.qcircle.api.constant.QCircleScheme;
import com.tencent.mobileqq.qfix.redirect.IPatchRedirector;
import com.tencent.mobileqq.qfix.redirect.PatchRedirectCenter;
import com.tencent.mobileqq.qroute.QRoute;
import com.tencent.mobileqq.selectmember.ResultRecord;
import com.tencent.mobileqq.sharepanel.forward.ForwarderUtils;
import com.tencent.mobileqq.sharepanel.launcher.SharePanelParam;
import com.tencent.mobileqq.sharepanel.model.SharePanelContactItem;
import com.tencent.mobileqq.sharepanel.share.data.IShareData;
import com.tencent.mobileqq.sharepanel.share.data.ImageShareData;
import com.tencent.mobileqq.sharepanel.share.data.ShareDataType;
import com.tencent.mobileqq.sharepanel.share.handler.QQFriendShareHandlerV2;
import com.tencent.mobileqq.sharepanel.share.handler.ad;
import com.tencent.mobileqq.sharepanel.share.handler.af;
import com.tencent.mobileqq.sharepanel.share.handler.r;
import com.tencent.mobileqq.sharepanel.share.handler.s;
import com.tencent.mobileqq.sharepanel.share.util.ShareHandlerUtils;
import com.tencent.mobileqq.sharepanel.util.SharePanelLoadingHandler;
import com.tencent.mobileqq.unitedconfig_android.api.IUnitedConfigManager;
import com.tencent.qphone.base.util.QLog;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.SourceDebugExtension;
import kotlinx.coroutines.BuildersKt__Builders_commonKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: P */
/* JADX INFO: loaded from: classes22.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001:\u0003\u0002\u0003\u0004¨\u0006\u0005"}, d2 = {"Lcom/tencent/mobileqq/sharepanel/share/ShareHandlerFragment;", "Lcom/tencent/mobileqq/app/QBaseFragment;", "a", "b", QCircleScheme.AttrQQPublish.INPUT_TAB_CAMERA, "qq-sharepanel-impl_release"}, k = 1, mv = {1, 9, 0})
@SourceDebugExtension({"SMAP\nShareHandlerFragment.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ShareHandlerFragment.kt\ncom/tencent/mobileqq/sharepanel/share/ShareHandlerFragment\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,425:1\n1#2:426\n*E\n"})
public final class ShareHandlerFragment extends QBaseFragment {
    static IPatchRedirector $redirector_;

    @Nullable
    private ArrayList<ResultRecord> A;

    @Nullable
    private SharePanelContactItem B;

    @Nullable
    private Bundle C;

    @Nullable
    private com.tencent.mobileqq.sharepanel.share.handler.f D;

    @Nullable
    private SharePanelLoadingHandler E;

    @NotNull
    private final c F;

    @Nullable
    private ActivityResultLauncher<Intent> G;

    @Nullable
    private ShareHandlerViewModel H;

    /* JADX INFO: renamed from: x, reason: collision with root package name */
    @Nullable
    private final SharePanelParam f358999x;

    /* JADX INFO: renamed from: y, reason: collision with root package name */
    @NotNull
    private String f359000y;

    /* JADX INFO: renamed from: z, reason: collision with root package name */
    @NotNull
    private ShareDataType f359001z;

    /* JADX INFO: compiled from: P */
    /* JADX INFO: loaded from: classes18.dex */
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

    /* JADX INFO: compiled from: P */
    private static final class b implements ActivityResultCallback<ActivityResult> {
        static IPatchRedirector $redirector_;

        /* JADX INFO: renamed from: d, reason: collision with root package name */
        @NotNull
        private final WeakReference<ShareHandlerFragment> f359002d;

        public b(@NotNull ShareHandlerFragment fragment) {
            Intrinsics.checkNotNullParameter(fragment, "fragment");
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 1)) {
                this.f359002d = new WeakReference<>(fragment);
            } else {
                iPatchRedirector.redirect((short) 1, (Object) this, (Object) fragment);
            }
        }

        @Override // androidx.activity.result.ActivityResultCallback
        public void onActivityResult(ActivityResult activityResult) {
            ActivityResult activityResult2 = activityResult;
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 2)) {
                iPatchRedirector.redirect((short) 2, (Object) this, (Object) activityResult2);
                return;
            }
            QLog.d("ShareHandlerFragment", 1, "onActivityResult " + (activityResult2 != null ? Integer.valueOf(activityResult2.getResultCode()) : null));
            ShareHandlerFragment shareHandlerFragment = this.f359002d.get();
            if (shareHandlerFragment == null) {
                QLog.d("ShareHandlerFragment", 1, "WeakActivityResultCallback result fragment is recycled");
                return;
            }
            com.tencent.mobileqq.sharepanel.share.handler.f fVar = shareHandlerFragment.D;
            if (fVar != null) {
                fVar.onActivityResult(activityResult2);
            }
        }
    }

    /* JADX INFO: compiled from: P */
    private static final class c implements ad {
        static IPatchRedirector $redirector_;

        /* JADX INFO: renamed from: a, reason: collision with root package name */
        @NotNull
        private final WeakReference<ShareHandlerFragment> f359003a;

        public c(@NotNull ShareHandlerFragment fragment) {
            Intrinsics.checkNotNullParameter(fragment, "fragment");
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 1)) {
                this.f359003a = new WeakReference<>(fragment);
            } else {
                iPatchRedirector.redirect((short) 1, (Object) this, (Object) fragment);
            }
        }

        @Override // com.tencent.mobileqq.sharepanel.share.handler.ad
        public void a(boolean z16, @Nullable Bundle bundle) {
            com.tencent.mobileqq.sharepanel.a aVarD;
            com.tencent.mobileqq.sharepanel.b bVarF;
            com.tencent.mobileqq.sharepanel.c cVarO;
            IPatchRedirector iPatchRedirector = $redirector_;
            if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 2)) {
                iPatchRedirector.redirect((short) 2, this, Boolean.valueOf(z16), bundle);
                return;
            }
            QLog.d("ShareHandlerFragment", 1, "result " + z16);
            final ShareHandlerFragment shareHandlerFragment = this.f359003a.get();
            if (shareHandlerFragment == null) {
                QLog.d("ShareHandlerFragment", 1, "ShareHandlerCallback result fragment is recycled");
                return;
            }
            String str = shareHandlerFragment.f359000y;
            com.tencent.mobileqq.sharepanel.share.handler.f fVar = shareHandlerFragment.D;
            SharePanelParam sharePanelParam = shareHandlerFragment.f358999x;
            if (z16 && ShareDataManager.f358993a.h(str)) {
                List<? extends ResultRecord> parcelableArrayList = bundle != null ? bundle.getParcelableArrayList("selectedTargets") : null;
                if (parcelableArrayList == null) {
                    parcelableArrayList = CollectionsKt.emptyList();
                }
                if (QLog.isDevelopLevel()) {
                    QLog.d("ShareHandlerFragment", 1, "forwardResult targetList: " + parcelableArrayList);
                }
                if (sharePanelParam != null && (cVarO = sharePanelParam.o()) != null) {
                    cVarO.a(true, parcelableArrayList);
                }
            }
            if (fVar instanceof r) {
                String str2 = Intrinsics.areEqual(str, "directForward") ? "qqfriend" : str;
                QLog.d("ShareHandlerFragment", 1, "onChannelShareSuccess " + str2 + " " + z16);
                if (z16 && sharePanelParam != null && (bVarF = sharePanelParam.f()) != null) {
                    bVarF.a(str2);
                }
            } else {
                QLog.d("ShareHandlerFragment", 1, "onAppendActionSuccess " + str + " " + z16);
                if (z16 && sharePanelParam != null && (aVarD = sharePanelParam.d()) != null) {
                    aVarD.a(str);
                }
            }
            if (z16 && sharePanelParam != null) {
                com.tencent.mobileqq.sharepanel.report.b.a aVar = com.tencent.mobileqq.sharepanel.report.b.f358979d;
                if (Intrinsics.areEqual(str, "directForward")) {
                    str = "qqchannel";
                }
                aVar.a(sharePanelParam, str);
            }
            ThreadManagerV2.checkAndRunOnUIThread(new Runnable() { // from class: com.tencent.mobileqq.sharepanel.share.g
                @Override // java.lang.Runnable
                public final void run() {
                    ShareHandlerFragment fragment = shareHandlerFragment;
                    Intrinsics.checkNotNullParameter(fragment, "$fragment");
                    fragment.Zf();
                }
            });
        }
    }

    /* JADX INFO: compiled from: P */
    public /* synthetic */ class d {
        static IPatchRedirector $redirector_;

        /* JADX INFO: renamed from: a, reason: collision with root package name */
        public static final /* synthetic */ int[] f359004a;

        static {
            IPatchRedirector redirector = PatchRedirectCenter.getRedirector(52231);
            $redirector_ = redirector;
            if (redirector != null && redirector.hasPatch((short) 1)) {
                redirector.redirect((short) 1);
                return;
            }
            int[] iArr = new int[ShareDataType.values().length];
            try {
                iArr[ShareDataType.IMAGE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            f359004a = iArr;
        }
    }

    static {
        IPatchRedirector redirector = PatchRedirectCenter.getRedirector(52585);
        $redirector_ = redirector;
        if (redirector == null || !redirector.hasPatch((short) 7)) {
            new a(null);
        } else {
            redirector.redirect((short) 7);
        }
    }

    public ShareHandlerFragment() {
        this(null);
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 2)) {
            iPatchRedirector.redirect((short) 2, this, null, 1, null);
        }
        IPatchRedirector iPatchRedirector2 = $redirector_;
        if (iPatchRedirector2 == null || !iPatchRedirector2.hasPatch((short) 6)) {
            return;
        }
        iPatchRedirector2.redirect((short) 6, (Object) this);
    }

    public static final void If(ShareHandlerFragment shareHandlerFragment) {
        SharePanelLoadingHandler sharePanelLoadingHandler = shareHandlerFragment.E;
        if (sharePanelLoadingHandler != null) {
            sharePanelLoadingHandler.b();
        }
    }

    public static final boolean Jf(ShareHandlerFragment shareHandlerFragment) {
        SharePanelParam sharePanelParam = shareHandlerFragment.f358999x;
        if (sharePanelParam != null) {
            return ForwarderUtils.f358240a.e(sharePanelParam, true);
        }
        return true;
    }

    public static final void Sf(ShareHandlerFragment shareHandlerFragment, IShareData iShareData) {
        String strD;
        List<ShareDataType> listEmptyList;
        SharePanelParam sharePanelParam = shareHandlerFragment.f358999x;
        if (sharePanelParam == null || (strD = sharePanelParam.D()) == null) {
            QLog.e("ShareHandlerFragment", 1, "onHandleShare: error sceneId is null");
            return;
        }
        QLog.i("ShareHandlerFragment", 1, "onHandleShare sceneId=" + strD + ", " + shareHandlerFragment.f359000y + MsgSummary.STR_COLON + iShareData.getDataType());
        com.tencent.mobileqq.sharepanel.share.handler.f fVar = shareHandlerFragment.D;
        if (fVar == null || (listEmptyList = fVar.j()) == null) {
            listEmptyList = CollectionsKt.emptyList();
        }
        if (listEmptyList.contains(iShareData.getDataType())) {
            com.tencent.mobileqq.sharepanel.share.handler.f fVar2 = shareHandlerFragment.D;
            if (fVar2 != null) {
                fVar2.f(iShareData, shareHandlerFragment.Xf(shareHandlerFragment.C));
            }
            if (shareHandlerFragment.D instanceof com.tencent.mobileqq.sharepanel.share.handler.e) {
                return;
            }
            shareHandlerFragment.Zf();
            return;
        }
        QLog.e("ShareHandlerFragment", 1, shareHandlerFragment.f359000y + "-" + iShareData.getDataType() + " is not supported");
        ShareHandlerUtils.f359274a.i("暂不支持当前操作");
        shareHandlerFragment.Zf();
    }

    public static final Object Tf(ShareHandlerFragment shareHandlerFragment, com.tencent.mobileqq.sharepanel.share.a aVar, af afVar, Continuation continuation) {
        String strD;
        SharePanelParam sharePanelParam = shareHandlerFragment.f358999x;
        if (sharePanelParam == null || (strD = sharePanelParam.D()) == null) {
            QLog.e("ShareHandlerFragment", 1, "onHandleShareWithoutData: error sceneId is null");
            return Unit.INSTANCE;
        }
        QLog.i("ShareHandlerFragment", 1, "onHandleShareWithoutData sceneId=" + strD + ", actionId=" + shareHandlerFragment.f359000y);
        afVar.n(shareHandlerFragment.F);
        afVar.o(shareHandlerFragment.E);
        Object objM = afVar.m(ShareDataInternalProviderKt.b(aVar), shareHandlerFragment.Xf(shareHandlerFragment.C), shareHandlerFragment.f358999x, continuation);
        return objM == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? objM : Unit.INSTANCE;
    }

    public static final IShareData Vf(ShareHandlerFragment shareHandlerFragment, ShareDataType shareDataType) {
        Bundle bundle;
        shareHandlerFragment.getClass();
        if (d.f359004a[shareDataType.ordinal()] != 1 || (bundle = shareHandlerFragment.C) == null) {
            return null;
        }
        return (ImageShareData) bundle.getParcelable("preGetImageShareData");
    }

    private final Bundle Xf(Bundle bundle) {
        String strD;
        if (bundle == null) {
            bundle = new Bundle();
        }
        SharePanelParam sharePanelParam = this.f358999x;
        if (sharePanelParam == null || (strD = sharePanelParam.D()) == null) {
            strD = "";
        }
        bundle.putString("key_scene_id", strD);
        SharePanelContactItem sharePanelContactItem = this.B;
        if (sharePanelContactItem != null) {
            bundle.putParcelable("sharePanelForwardContact", sharePanelContactItem);
        }
        return bundle;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean Yf() {
        com.tencent.mobileqq.sharepanel.share.handler.f fVarA = e.f359183a.a(this.f359000y);
        if (fVarA != null) {
            fVarA.h(getActivity());
        } else {
            fVarA = null;
        }
        this.D = fVarA;
        if (fVarA == null) {
            QLog.e("ShareHandlerFragment", 1, "shareHandler is null, actionId:" + this.f359000y);
            ShareHandlerUtils.f359274a.i("暂不支持当前操作");
            Zf();
            return false;
        }
        if (fVarA instanceof s) {
            SharePanelParam sharePanelParam = this.f358999x;
            if (sharePanelParam != null ? ForwarderUtils.f358240a.e(sharePanelParam, true) : true) {
                QQFriendShareHandlerV2 qQFriendShareHandlerV2 = new QQFriendShareHandlerV2();
                qQFriendShareHandlerV2.g(this.f359000y);
                this.D = qQFriendShareHandlerV2;
            }
        }
        com.tencent.mobileqq.sharepanel.share.handler.f fVar = this.D;
        com.tencent.mobileqq.sharepanel.share.handler.e eVar = fVar instanceof com.tencent.mobileqq.sharepanel.share.handler.e ? (com.tencent.mobileqq.sharepanel.share.handler.e) fVar : null;
        if (eVar != null) {
            eVar.m(this.F);
            eVar.i(this.G);
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void Zf() {
        FragmentActivity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            activity.getSupportFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
        } catch (Exception e16) {
            QLog.e("ShareHandlerFragment", 1, "removeFragment error ", e16);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showLoading() {
        FragmentActivity activity;
        SharePanelParam sharePanelParam = this.f358999x;
        boolean z16 = false;
        if (sharePanelParam != null && !sharePanelParam.j()) {
            z16 = true;
        }
        if (z16 || (activity = getActivity()) == null) {
            return;
        }
        if (this.E == null) {
            this.E = new SharePanelLoadingHandler(activity);
        }
        SharePanelLoadingHandler sharePanelLoadingHandler = this.E;
        if (sharePanelLoadingHandler != null) {
            com.tencent.mobileqq.sharepanel.util.a.a(sharePanelLoadingHandler, null, 1, null);
        }
    }

    @Override // com.tencent.mobileqq.app.QBaseFragment, com.tencent.biz.richframework.compat.CompatPublicFragment, androidx.fragment.app.Fragment
    public void onCreate(@Nullable Bundle bundle) {
        SharePanelParam sharePanelParam;
        LiveData<ShareHandlerViewModel.b> liveDataQ2;
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 3)) {
            iPatchRedirector.redirect((short) 3, (Object) this, (Object) bundle);
            return;
        }
        super.onCreate(bundle);
        Bundle arguments = getArguments();
        if (arguments != null) {
            String string = arguments.getString("actionId", "");
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            this.f359000y = string;
            ShareDataType shareDataType = (ShareDataType) ArraysKt.getOrNull(ShareDataType.values(), arguments.getInt("shareDataType"));
            if (shareDataType == null) {
                shareDataType = ShareDataType.UNKNOWN;
            }
            this.f359001z = shareDataType;
            this.A = arguments.getParcelableArrayList("selectedTargets");
            this.B = (SharePanelContactItem) arguments.getParcelable("contact");
            this.C = arguments.getBundle("shareHandlerExtra");
        }
        if (this.f358999x == null) {
            Zf();
            return;
        }
        this.G = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new b(this));
        if (!((IUnitedConfigManager) QRoute.api(IUnitedConfigManager.class)).isSwitchOn("share_panel_handler_dispatch_v2", true)) {
            BuildersKt__Builders_commonKt.launch$default(LifecycleOwnerKt.getLifecycleScope(this), null, null, new ShareHandlerFragment$dispatchToShareHandler$1(this, null), 3, null);
            return;
        }
        ShareHandlerViewModel shareHandlerViewModel = (ShareHandlerViewModel) new ViewModelProvider(this).get(ShareHandlerViewModel.class);
        this.H = shareHandlerViewModel;
        if (shareHandlerViewModel != null && (liveDataQ2 = shareHandlerViewModel.q2()) != null) {
            final Function1<ShareHandlerViewModel.b, Unit> function1 = new Function1<ShareHandlerViewModel.b, Unit>() { // from class: com.tencent.mobileqq.sharepanel.share.ShareHandlerFragment$observeShareDataState$1
                static IPatchRedirector $redirector_;

                {
                    super(1);
                    IPatchRedirector iPatchRedirector2 = $redirector_;
                    if (iPatchRedirector2 == null || !iPatchRedirector2.hasPatch((short) 1)) {
                        return;
                    }
                    iPatchRedirector2.redirect((short) 1, (Object) this, (Object) this.this$0);
                }

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(ShareHandlerViewModel.b bVar) {
                    invoke2(bVar);
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2(ShareHandlerViewModel.b bVar) {
                    IPatchRedirector iPatchRedirector2 = $redirector_;
                    if (iPatchRedirector2 != null && iPatchRedirector2.hasPatch((short) 2)) {
                        iPatchRedirector2.redirect((short) 2, (Object) this, (Object) bVar);
                        return;
                    }
                    if (bVar instanceof ShareHandlerViewModel.b.C5005b) {
                        ShareHandlerFragment.If(this.this$0);
                        ShareHandlerFragment.Sf(this.this$0, ((ShareHandlerViewModel.b.C5005b) bVar).a());
                    } else if (bVar instanceof ShareHandlerViewModel.b.a) {
                        QLog.e("ShareHandlerFragment", 1, "getShareData error: " + ((ShareHandlerViewModel.b.a) bVar).a());
                        ShareHandlerFragment.If(this.this$0);
                        this.this$0.Zf();
                    }
                }
            };
            liveDataQ2.observe(this, new Observer() { // from class: com.tencent.mobileqq.sharepanel.share.f
                @Override // androidx.lifecycle.Observer
                public final void onChanged(Object obj) {
                    IPatchRedirector iPatchRedirector2 = ShareHandlerFragment.$redirector_;
                    Function1 tmp0 = function1;
                    Intrinsics.checkNotNullParameter(tmp0, "$tmp0");
                    tmp0.invoke(obj);
                }
            });
        }
        QLog.i("ShareHandlerFragment", 1, "dispatchToShareHandler " + this.f359000y + " " + this.f359001z);
        if (Yf() && (sharePanelParam = this.f358999x) != null) {
            showLoading();
            com.tencent.mobileqq.sharepanel.share.handler.f fVar = this.D;
            af afVar = fVar instanceof af ? (af) fVar : null;
            if (afVar != null) {
                BuildersKt__Builders_commonKt.launch$default(LifecycleOwnerKt.getLifecycleScope(this), null, null, new ShareHandlerFragment$dispatchUnknownTypeShareHandler$1(sharePanelParam, this, afVar, null), 3, null);
                return;
            }
            ShareHandlerViewModel shareHandlerViewModel2 = this.H;
            if (shareHandlerViewModel2 != null) {
                String str = this.f359000y;
                ShareDataType shareDataType2 = this.f359001z;
                SharePanelParam sharePanelParam2 = this.f358999x;
                shareHandlerViewModel2.p2(sharePanelParam, str, shareDataType2, sharePanelParam2 != null ? ForwarderUtils.f358240a.e(sharePanelParam2, true) : true, this.B, this.A, this.C, this.E);
            }
        }
    }

    @Override // com.tencent.mobileqq.app.QBaseFragment, com.tencent.biz.richframework.compat.CompatPublicFragment, androidx.fragment.app.Fragment
    public void onDestroy() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 5)) {
            iPatchRedirector.redirect((short) 5, (Object) this);
            return;
        }
        super.onDestroy();
        com.tencent.mobileqq.sharepanel.share.handler.f fVar = this.D;
        if (fVar != null) {
            fVar.onDestroy();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 4)) {
            iPatchRedirector.redirect((short) 4, (Object) this);
            return;
        }
        super.onDestroyView();
        SharePanelLoadingHandler sharePanelLoadingHandler = this.E;
        if (sharePanelLoadingHandler != null) {
            sharePanelLoadingHandler.b();
        }
    }

    public ShareHandlerFragment(@Nullable SharePanelParam sharePanelParam) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 1)) {
            iPatchRedirector.redirect((short) 1, (Object) this, (Object) sharePanelParam);
            return;
        }
        this.f358999x = sharePanelParam;
        this.f359000y = "";
        this.f359001z = ShareDataType.UNKNOWN;
        this.F = new c(this);
    }
}
