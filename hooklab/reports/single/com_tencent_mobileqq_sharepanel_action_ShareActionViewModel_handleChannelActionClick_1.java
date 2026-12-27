package com.tencent.mobileqq.sharepanel.action;

import com.tencent.mobileqq.R;
import com.tencent.mobileqq.filemanager.assistant.api.IFileAssistantNodeIdentityApi;
import com.tencent.mobileqq.qfix.redirect.IPatchRedirector;
import com.tencent.mobileqq.qroute.QRoute;
import com.tencent.mobileqq.sharepanel.forward.ForwarderUtils;
import com.tencent.mobileqq.sharepanel.launcher.SharePanelParam;
import com.tencent.mobileqq.sharepanel.model.ShareConfirmAction;
import com.tencent.mobileqq.sharepanel.model.SharePanelContactItem;
import com.tencent.mobileqq.sharepanel.q;
import com.tencent.mobileqq.sharepanel.share.util.ShareHandlerUtils;
import com.tencent.mobileqq.statistics.QQBeaconReport;
import com.tencent.qphone.base.util.BaseApplication;
import com.tencent.qphone.base.util.QLog;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.DebugProbesKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.CancellableContinuation;
import kotlinx.coroutines.CancellableContinuationImpl;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import p025mqq.app.AppRuntime;
import p025mqq.app.MobileQQ;

/* JADX INFO: compiled from: P */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000\n\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0000\u0010\u0002\u001a\u00020\u0001*\u00020\u0000H\u008a@"}, d2 = {"Lkotlinx/coroutines/CoroutineScope;", "", "<anonymous>"}, k = 3, mv = {1, 9, 0})
@DebugMetadata(c = "com.tencent.mobileqq.sharepanel.action.ShareActionViewModel$handleChannelActionClick$1", f = "ShareActionViewModel.kt", i = {0, 1, 2}, l = {69, 77, 84, 139}, m = "invokeSuspend", n = {"$this$launch", "$this$launch", "$this$launch"}, s = {"L$0", "L$0", "L$0"})
final class ShareActionViewModel$handleChannelActionClick$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
    static IPatchRedirector $redirector_;
    final /* synthetic */ d $item;
    final /* synthetic */ SharePanelParam $param;
    private /* synthetic */ Object L$0;
    int label;
    final /* synthetic */ ShareActionViewModel this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    ShareActionViewModel$handleChannelActionClick$1(d dVar, SharePanelParam sharePanelParam, ShareActionViewModel shareActionViewModel, Continuation<? super ShareActionViewModel$handleChannelActionClick$1> continuation) {
        super(2, continuation);
        this.$item = dVar;
        this.$param = sharePanelParam;
        this.this$0 = shareActionViewModel;
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 1)) {
            return;
        }
        iPatchRedirector.redirect((short) 1, this, dVar, sharePanelParam, shareActionViewModel, continuation);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    @NotNull
    public final Continuation<Unit> create(@Nullable Object obj, @NotNull Continuation<?> continuation) {
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 3)) {
            return (Continuation) iPatchRedirector.redirect((short) 3, (Object) this, obj, (Object) continuation);
        }
        ShareActionViewModel$handleChannelActionClick$1 shareActionViewModel$handleChannelActionClick$1 = new ShareActionViewModel$handleChannelActionClick$1(this.$item, this.$param, this.this$0, continuation);
        shareActionViewModel$handleChannelActionClick$1.L$0 = obj;
        return shareActionViewModel$handleChannelActionClick$1;
    }

    /* JADX WARN: Code duplicated, block: B:100:0x0262  */
    /* JADX WARN: Code duplicated, block: B:102:0x0265  */
    /* JADX WARN: Code duplicated, block: B:104:0x0277  */
    /* JADX WARN: Code duplicated, block: B:105:0x0279  */
    /* JADX WARN: Code duplicated, block: B:108:0x027d  */
    /* JADX WARN: Code duplicated, block: B:110:0x0280  */
    /* JADX WARN: Code duplicated, block: B:111:0x0285  */
    /* JADX WARN: Code duplicated, block: B:113:0x0288  */
    /* JADX WARN: Code duplicated, block: B:117:0x0290  */
    /* JADX WARN: Code duplicated, block: B:120:0x0297  */
    /* JADX WARN: Code duplicated, block: B:121:0x0299  */
    /* JADX WARN: Code duplicated, block: B:123:0x029c  */
    /* JADX WARN: Code duplicated, block: B:125:0x02a2  */
    /* JADX WARN: Code duplicated, block: B:126:0x02a4  */
    /* JADX WARN: Code duplicated, block: B:129:0x02a8  */
    /* JADX WARN: Code duplicated, block: B:132:0x02d3  */
    /* JADX WARN: Code duplicated, block: B:133:0x02d5  */
    /* JADX WARN: Code duplicated, block: B:136:0x02dc  */
    /* JADX WARN: Code duplicated, block: B:138:0x02f8  */
    /* JADX WARN: Code duplicated, block: B:140:0x02fb  */
    /* JADX WARN: Code duplicated, block: B:143:0x031b  */
    /* JADX WARN: Code duplicated, block: B:146:0x0325  */
    /* JADX WARN: Code duplicated, block: B:149:0x0354 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:37:0x00cd A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:40:0x00da  */
    /* JADX WARN: Code duplicated, block: B:45:0x00fc  */
    /* JADX WARN: Code duplicated, block: B:47:0x0111  */
    /* JADX WARN: Code duplicated, block: B:48:0x011b  */
    /* JADX WARN: Code duplicated, block: B:51:0x012c  */
    /* JADX WARN: Code duplicated, block: B:52:0x0130  */
    /* JADX WARN: Code duplicated, block: B:54:0x0134  */
    /* JADX WARN: Code duplicated, block: B:56:0x013a  */
    /* JADX WARN: Code duplicated, block: B:57:0x0145  */
    /* JADX WARN: Code duplicated, block: B:59:0x014b  */
    /* JADX WARN: Code duplicated, block: B:60:0x0154  */
    /* JADX WARN: Code duplicated, block: B:63:0x015b A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:67:0x0188  */
    /* JADX WARN: Code duplicated, block: B:69:0x019d  */
    /* JADX WARN: Code duplicated, block: B:71:0x01a5  */
    /* JADX WARN: Code duplicated, block: B:72:0x01aa  */
    /* JADX WARN: Code duplicated, block: B:74:0x01ad  */
    /* JADX WARN: Code duplicated, block: B:77:0x01d2  */
    /* JADX WARN: Code duplicated, block: B:79:0x01e7  */
    /* JADX WARN: Code duplicated, block: B:80:0x01e9  */
    /* JADX WARN: Code duplicated, block: B:82:0x01ec  */
    /* JADX WARN: Code duplicated, block: B:84:0x0218  */
    /* JADX WARN: Code duplicated, block: B:86:0x0227  */
    /* JADX WARN: Code duplicated, block: B:87:0x022f  */
    /* JADX WARN: Code duplicated, block: B:89:0x0238  */
    /* JADX WARN: Code duplicated, block: B:92:0x0250  */
    /* JADX WARN: Code duplicated, block: B:94:0x0256  */
    /* JADX WARN: Code duplicated, block: B:96:0x025c  */
    /* JADX WARN: Code duplicated, block: B:97:0x025e  */
    /* JADX WARN: Instruction removed from duplicated block: B:82:0x01ec, please report this as an issue */
    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    @Nullable
    public final Object invokeSuspend(@NotNull Object obj) {
        CoroutineScope coroutineScope;
        SharePanelParam sharePanelParam;
        d dVar;
        com.tencent.mobileqq.sharepanel.launcher.ipc.a aVarB;
        com.tencent.mobileqq.sharepanel.d dVarC;
        boolean zInterceptActionClick;
        com.tencent.mobileqq.sharepanel.d dVarC2;
        Function1<Boolean, Unit> function1;
        boolean zBooleanValue;
        String strA;
        boolean z16;
        String strA2;
        SharePanelContactItem sharePanelContactItem;
        pz1.c cVarResolveNewFileAssistantTarget;
        SharePanelContactItem sharePanelContactItemA;
        String strD;
        Long lValueOf;
        boolean z17;
        String str;
        boolean z18;
        boolean z19;
        boolean z25;
        boolean z26;
        com.tencent.mobileqq.sharepanel.share.i iVarH;
        String strD2;
        d dVar2;
        AppRuntime appRuntimePeekAppRuntime;
        String currentAccountUin;
        IPatchRedirector iPatchRedirector = $redirector_;
        if (iPatchRedirector != null && iPatchRedirector.hasPatch((short) 2)) {
            return iPatchRedirector.redirect((short) 2, (Object) this, obj);
        }
        Object objA = obj;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i16 = this.label;
        if (i16 == 0) {
            ResultKt.throwOnFailure(obj);
            coroutineScope = (CoroutineScope) this.L$0;
            ShareConfirmAction shareChannel = this.$item instanceof ShareChannelItem ? new ShareConfirmAction.ShareChannel(this.$item.a()) : new ShareConfirmAction.AppendAction(this.$item.a());
            if (!Intrinsics.areEqual(this.$item.a(), "qqfriend") || !ForwarderUtils.f358240a.e(this.$param, true)) {
                com.tencent.mobileqq.sharepanel.util.c cVar = com.tencent.mobileqq.sharepanel.util.c.f359291a;
                q qVarE = this.$param.E();
                this.L$0 = coroutineScope;
                this.label = 1;
                objA = cVar.a(qVarE, shareChannel, this);
                if (objA == coroutine_suspended) {
                    return coroutine_suspended;
                }
            }
            this.this$0.p2().postValue(null);
            this.L$0 = coroutineScope;
            this.label = 2;
            if (DelayKt.delay(100L, this) == coroutine_suspended) {
                return coroutine_suspended;
            }
            if (Intrinsics.areEqual(this.$item.a(), "qqfriend")) {
            }
            ShareActionViewModel shareActionViewModel = this.this$0;
            sharePanelParam = this.$param;
            dVar = this.$item;
            this.L$0 = coroutineScope;
            this.label = 3;
            IPatchRedirector iPatchRedirector2 = ShareActionViewModel.$redirector_;
            shareActionViewModel.getClass();
            aVarB = sharePanelParam.b();
            if (aVarB != null) {
                final CancellableContinuationImpl cancellableContinuationImpl = new CancellableContinuationImpl(IntrinsicsKt.intercepted(this), 1);
                cancellableContinuationImpl.initCancellability();
                function1 = new Function1<Boolean, Unit>(cancellableContinuationImpl) { // from class: com.tencent.mobileqq.sharepanel.action.ShareActionViewModel$interceptActionClick$2$callback$1
                    static IPatchRedirector $redirector_;
                    final /* synthetic */ CancellableContinuation<Boolean> $continuation;

                    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                    /* JADX WARN: Multi-variable type inference failed */
                    {
                        super(1);
                        this.$continuation = cancellableContinuationImpl;
                        IPatchRedirector iPatchRedirector3 = $redirector_;
                        if (iPatchRedirector3 == null || !iPatchRedirector3.hasPatch((short) 1)) {
                            return;
                        }
                        iPatchRedirector3.redirect((short) 1, (Object) this, (Object) cancellableContinuationImpl);
                    }

                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Unit invoke(Boolean bool) {
                        invoke(bool.booleanValue());
                        return Unit.INSTANCE;
                    }

                    public final void invoke(boolean z27) {
                        IPatchRedirector iPatchRedirector3 = $redirector_;
                        if (iPatchRedirector3 != null && iPatchRedirector3.hasPatch((short) 2)) {
                            iPatchRedirector3.redirect((short) 2, (Object) this, z27);
                            return;
                        }
                        CancellableContinuation<Boolean> cancellableContinuation = this.$continuation;
                        Boolean boolValueOf = Boolean.valueOf(z27);
                        if (cancellableContinuation.isActive()) {
                            cancellableContinuation.resumeWith(Result.m495constructorimpl(boolValueOf));
                            return;
                        }
                        QLog.d("ShareActionViewModel", 1, "handleChannelClick resume error: " + z27);
                    }
                };
                if (dVar instanceof ShareChannelItem) {
                    aVarB.b(((ShareChannelItem) dVar).n(), function1);
                } else {
                    aVarB.a(dVar.a(), function1);
                }
                objA = cancellableContinuationImpl.getResult();
                if (objA == IntrinsicsKt.getCOROUTINE_SUSPENDED()) {
                    DebugProbesKt.probeCoroutineSuspended(this);
                }
            } else {
                if (dVar instanceof ShareChannelItem) {
                    dVarC2 = sharePanelParam.c();
                    if (dVarC2 != null) {
                        zInterceptActionClick = dVarC2.interceptChannelClick(((ShareChannelItem) dVar).n());
                    } else {
                        zInterceptActionClick = false;
                    }
                } else {
                    dVarC = sharePanelParam.c();
                    if (dVarC != null) {
                        zInterceptActionClick = dVarC.interceptActionClick(dVar.a());
                    } else {
                        zInterceptActionClick = false;
                    }
                }
                objA = Boxing.boxBoolean(zInterceptActionClick);
            }
            if (objA == coroutine_suspended) {
                return coroutine_suspended;
            }
            zBooleanValue = ((Boolean) objA).booleanValue();
            QLog.d("ShareActionViewModel", 1, "handleChannelActionClick " + this.$item.a() + " intercept:" + zBooleanValue);
            if (zBooleanValue) {
                ShareActionViewModel shareActionViewModel2 = this.this$0;
                strD2 = this.$param.D();
                dVar2 = this.$item;
                IPatchRedirector iPatchRedirector3 = ShareActionViewModel.$redirector_;
                shareActionViewModel2.getClass();
                if (dVar2.b()) {
                    appRuntimePeekAppRuntime = MobileQQ.sMobileQQ.peekAppRuntime();
                    if (appRuntimePeekAppRuntime != null) {
                        currentAccountUin = appRuntimePeekAppRuntime.getCurrentAccountUin();
                    } else {
                        currentAccountUin = null;
                    }
                    if (currentAccountUin == null) {
                        currentAccountUin = "";
                    }
                    QQBeaconReport.report(currentAccountUin, "share_panel_biz_intercept_report", MapsKt.mapOf(TuplesKt.to("sceneId", strD2), TuplesKt.to("actionId", dVar2.a())));
                }
            }
            if (!zBooleanValue) {
                ShareActionViewModel shareActionViewModel3 = this.this$0;
                strA = this.$item.a();
                IPatchRedirector iPatchRedirector4 = ShareActionViewModel.$redirector_;
                shareActionViewModel3.getClass();
                if (com.tencent.mobileqq.sharepanel.share.e.f359183a.a(strA) != null) {
                    z16 = true;
                } else {
                    z16 = false;
                }
                if (!z16) {
                    QLog.e("ShareActionViewModel", 1, "handleChannelActionClick cannot found shareHandler, " + this.$item.a());
                    ShareHandlerUtils.f359274a.i("暂不支持当前操作");
                    this.this$0.q2().postValue(null);
                    return Unit.INSTANCE;
                }
                strA2 = this.$item.a();
                if (Intrinsics.areEqual(strA2, "mypc")) {
                    sharePanelContactItemA = SharePanelContactItem.f358742t.a();
                } else {
                    if (Intrinsics.areEqual(strA2, "file_assistant")) {
                        this.this$0.getClass();
                        cVarResolveNewFileAssistantTarget = ((IFileAssistantNodeIdentityApi) QRoute.api(IFileAssistantNodeIdentityApi.class)).resolveNewFileAssistantTarget();
                        if (cVarResolveNewFileAssistantTarget != null) {
                            strD = cVarResolveNewFileAssistantTarget.d();
                            if (strD == null) {
                                lValueOf = Long.valueOf(cVarResolveNewFileAssistantTarget.c());
                                if (lValueOf.longValue() != 0) {
                                    z17 = true;
                                } else {
                                    z17 = false;
                                }
                                if (!z17) {
                                    lValueOf = null;
                                }
                                if (lValueOf != null) {
                                    strD = lValueOf.toString();
                                } else {
                                    strD = null;
                                }
                                if (strD == null) {
                                    strD = "";
                                }
                            } else {
                                if (strD.length() > 0) {
                                    z26 = true;
                                } else {
                                    z26 = false;
                                }
                                if (!z26) {
                                    strD = null;
                                }
                                if (strD == null) {
                                    lValueOf = Long.valueOf(cVarResolveNewFileAssistantTarget.c());
                                    if (lValueOf.longValue() != 0) {
                                        z17 = true;
                                    } else {
                                        z17 = false;
                                    }
                                    if (!z17) {
                                        lValueOf = null;
                                    }
                                    if (lValueOf != null) {
                                        strD = lValueOf.toString();
                                    } else {
                                        strD = null;
                                    }
                                    if (strD == null) {
                                        strD = "";
                                    }
                                }
                            }
                            String strB = cVarResolveNewFileAssistantTarget.b();
                            if (strB != null) {
                            }
                            if (strD.length() == 0) {
                                z18 = true;
                            } else {
                                z18 = false;
                            }
                            if (!z18) {
                                if (str.length() == 0) {
                                    z25 = true;
                                } else {
                                    z25 = false;
                                }
                                if (z25) {
                                    int iC = com.tencent.nt.adapter.session.c.c(cVarResolveNewFileAssistantTarget.a());
                                    String string = BaseApplication.context.getString(R.string._2yb_res_0x7f123b56);
                                    Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                                    SharePanelContactItem sharePanelContactItem2 = new SharePanelContactItem(strD, iC, string);
                                    sharePanelContactItem2.x(str);
                                    sharePanelContactItem2.t(cVarResolveNewFileAssistantTarget.a());
                                    sharePanelContactItemA = sharePanelContactItem2;
                                }
                            }
                            if (strD.length() > 0) {
                                z19 = true;
                            } else {
                                z19 = false;
                            }
                            if (str.length() > 0) {
                            }
                            QLog.w("ShareActionViewModel", 1, "createFileAssistantContact invalid file assistant identity hasUin:" + z19 + " hasUid:" + (str.length() > 0));
                            sharePanelContactItemA = null;
                        } else {
                            sharePanelContactItemA = null;
                        }
                        if (sharePanelContactItemA == null) {
                            ShareActionViewModel shareActionViewModel4 = this.this$0;
                            ShareHandlerUtils shareHandlerUtils = ShareHandlerUtils.f359274a;
                            String string2 = BaseApplication.context.getString(R.string.ybb);
                            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                            shareHandlerUtils.i(string2);
                            shareActionViewModel4.q2().postValue(null);
                            return Unit.INSTANCE;
                        }
                    } else {
                        sharePanelContactItem = null;
                    }
                    iVarH = this.$param.H();
                    if (iVarH != null) {
                        com.tencent.mobileqq.sharepanel.share.h.a(iVarH, this.$param, this.$item.a(), this.$item.g(), sharePanelContactItem, null, ShareActionViewModel.o2(this.this$0, this.$item.a()), 16, null);
                    }
                }
                sharePanelContactItem = sharePanelContactItemA;
                iVarH = this.$param.H();
                if (iVarH != null) {
                    com.tencent.mobileqq.sharepanel.share.h.a(iVarH, this.$param, this.$item.a(), this.$item.g(), sharePanelContactItem, null, ShareActionViewModel.o2(this.this$0, this.$item.a()), 16, null);
                }
            }
            this.L$0 = null;
            this.label = 4;
            if (DelayKt.delay(10L, this) == coroutine_suspended) {
                return coroutine_suspended;
            }
            this.this$0.q2().postValue(null);
            return Unit.INSTANCE;
        }
        if (i16 == 1) {
            coroutineScope = (CoroutineScope) this.L$0;
            ResultKt.throwOnFailure(obj);
        } else if (i16 == 2) {
            coroutineScope = (CoroutineScope) this.L$0;
            ResultKt.throwOnFailure(obj);
            if (Intrinsics.areEqual(this.$item.a(), "qqfriend") || !ForwarderUtils.f358240a.e(this.$param, true)) {
                ShareActionViewModel shareActionViewModel5 = this.this$0;
                sharePanelParam = this.$param;
                dVar = this.$item;
                this.L$0 = coroutineScope;
                this.label = 3;
                IPatchRedirector iPatchRedirector5 = ShareActionViewModel.$redirector_;
                shareActionViewModel5.getClass();
                aVarB = sharePanelParam.b();
                if (aVarB != null) {
                    final CancellableContinuation<? super Boolean> cancellableContinuationImpl2 = new CancellableContinuationImpl(IntrinsicsKt.intercepted(this), 1);
                    cancellableContinuationImpl2.initCancellability();
                    function1 = new Function1<Boolean, Unit>(cancellableContinuationImpl2) { // from class: com.tencent.mobileqq.sharepanel.action.ShareActionViewModel$interceptActionClick$2$callback$1
                        static IPatchRedirector $redirector_;
                        final /* synthetic */ CancellableContinuation<Boolean> $continuation;

                        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                        /* JADX WARN: Multi-variable type inference failed */
                        {
                            super(1);
                            this.$continuation = cancellableContinuationImpl2;
                            IPatchRedirector iPatchRedirector6 = $redirector_;
                            if (iPatchRedirector6 == null || !iPatchRedirector6.hasPatch((short) 1)) {
                                return;
                            }
                            iPatchRedirector6.redirect((short) 1, (Object) this, (Object) cancellableContinuationImpl2);
                        }

                        @Override // kotlin.jvm.functions.Function1
                        public /* bridge */ /* synthetic */ Unit invoke(Boolean bool) {
                            invoke(bool.booleanValue());
                            return Unit.INSTANCE;
                        }

                        public final void invoke(boolean z27) {
                            IPatchRedirector iPatchRedirector6 = $redirector_;
                            if (iPatchRedirector6 != null && iPatchRedirector6.hasPatch((short) 2)) {
                                iPatchRedirector6.redirect((short) 2, (Object) this, z27);
                                return;
                            }
                            CancellableContinuation<Boolean> cancellableContinuation = this.$continuation;
                            Boolean boolValueOf = Boolean.valueOf(z27);
                            if (cancellableContinuation.isActive()) {
                                cancellableContinuation.resumeWith(Result.m495constructorimpl(boolValueOf));
                                return;
                            }
                            QLog.d("ShareActionViewModel", 1, "handleChannelClick resume error: " + z27);
                        }
                    };
                    if (dVar instanceof ShareChannelItem) {
                        aVarB.b(((ShareChannelItem) dVar).n(), function1);
                    } else {
                        aVarB.a(dVar.a(), function1);
                    }
                    objA = cancellableContinuationImpl2.getResult();
                    if (objA == IntrinsicsKt.getCOROUTINE_SUSPENDED()) {
                        DebugProbesKt.probeCoroutineSuspended(this);
                    }
                } else {
                    if (dVar instanceof ShareChannelItem) {
                        dVarC2 = sharePanelParam.c();
                        if (dVarC2 != null) {
                            zInterceptActionClick = dVarC2.interceptChannelClick(((ShareChannelItem) dVar).n());
                        } else {
                            zInterceptActionClick = false;
                        }
                    } else {
                        dVarC = sharePanelParam.c();
                        if (dVarC != null) {
                            zInterceptActionClick = dVarC.interceptActionClick(dVar.a());
                        } else {
                            zInterceptActionClick = false;
                        }
                    }
                    objA = Boxing.boxBoolean(zInterceptActionClick);
                }
                if (objA == coroutine_suspended) {
                    return coroutine_suspended;
                }
                zBooleanValue = ((Boolean) objA).booleanValue();
            } else {
                zBooleanValue = false;
            }
            QLog.d("ShareActionViewModel", 1, "handleChannelActionClick " + this.$item.a() + " intercept:" + zBooleanValue);
            if (zBooleanValue) {
                ShareActionViewModel shareActionViewModel6 = this.this$0;
                strD2 = this.$param.D();
                dVar2 = this.$item;
                IPatchRedirector iPatchRedirector6 = ShareActionViewModel.$redirector_;
                shareActionViewModel6.getClass();
                if (dVar2.b()) {
                    appRuntimePeekAppRuntime = MobileQQ.sMobileQQ.peekAppRuntime();
                    if (appRuntimePeekAppRuntime != null) {
                        currentAccountUin = appRuntimePeekAppRuntime.getCurrentAccountUin();
                    } else {
                        currentAccountUin = null;
                    }
                    if (currentAccountUin == null) {
                        currentAccountUin = "";
                    }
                    QQBeaconReport.report(currentAccountUin, "share_panel_biz_intercept_report", MapsKt.mapOf(TuplesKt.to("sceneId", strD2), TuplesKt.to("actionId", dVar2.a())));
                }
            }
            if (!zBooleanValue) {
                ShareActionViewModel shareActionViewModel7 = this.this$0;
                strA = this.$item.a();
                IPatchRedirector iPatchRedirector7 = ShareActionViewModel.$redirector_;
                shareActionViewModel7.getClass();
                if (com.tencent.mobileqq.sharepanel.share.e.f359183a.a(strA) != null) {
                    z16 = true;
                } else {
                    z16 = false;
                }
                if (!z16) {
                    QLog.e("ShareActionViewModel", 1, "handleChannelActionClick cannot found shareHandler, " + this.$item.a());
                    ShareHandlerUtils.f359274a.i("暂不支持当前操作");
                    this.this$0.q2().postValue(null);
                    return Unit.INSTANCE;
                }
                strA2 = this.$item.a();
                if (Intrinsics.areEqual(strA2, "mypc")) {
                    sharePanelContactItemA = SharePanelContactItem.f358742t.a();
                } else {
                    if (Intrinsics.areEqual(strA2, "file_assistant")) {
                        this.this$0.getClass();
                        cVarResolveNewFileAssistantTarget = ((IFileAssistantNodeIdentityApi) QRoute.api(IFileAssistantNodeIdentityApi.class)).resolveNewFileAssistantTarget();
                        if (cVarResolveNewFileAssistantTarget != null) {
                            strD = cVarResolveNewFileAssistantTarget.d();
                            if (strD == null) {
                                lValueOf = Long.valueOf(cVarResolveNewFileAssistantTarget.c());
                                if (lValueOf.longValue() != 0) {
                                    z17 = true;
                                } else {
                                    z17 = false;
                                }
                                if (!z17) {
                                    lValueOf = null;
                                }
                                if (lValueOf != null) {
                                    strD = lValueOf.toString();
                                } else {
                                    strD = null;
                                }
                                if (strD == null) {
                                    strD = "";
                                }
                            } else {
                                if (strD.length() > 0) {
                                    z26 = true;
                                } else {
                                    z26 = false;
                                }
                                if (!z26) {
                                    strD = null;
                                }
                                if (strD == null) {
                                    lValueOf = Long.valueOf(cVarResolveNewFileAssistantTarget.c());
                                    if (lValueOf.longValue() != 0) {
                                        z17 = true;
                                    } else {
                                        z17 = false;
                                    }
                                    if (!z17) {
                                        lValueOf = null;
                                    }
                                    if (lValueOf != null) {
                                        strD = lValueOf.toString();
                                    } else {
                                        strD = null;
                                    }
                                    if (strD == null) {
                                        strD = "";
                                    }
                                }
                            }
                            String strB2 = cVarResolveNewFileAssistantTarget.b();
                            if (strB2 != null) {
                            }
                            if (strD.length() == 0) {
                                z18 = true;
                            } else {
                                z18 = false;
                            }
                            if (!z18) {
                                if (str.length() == 0) {
                                    z25 = true;
                                } else {
                                    z25 = false;
                                }
                                if (z25) {
                                    int iC2 = com.tencent.nt.adapter.session.c.c(cVarResolveNewFileAssistantTarget.a());
                                    String string3 = BaseApplication.context.getString(R.string._2yb_res_0x7f123b56);
                                    Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
                                    SharePanelContactItem sharePanelContactItem3 = new SharePanelContactItem(strD, iC2, string3);
                                    sharePanelContactItem3.x(str);
                                    sharePanelContactItem3.t(cVarResolveNewFileAssistantTarget.a());
                                    sharePanelContactItemA = sharePanelContactItem3;
                                }
                            }
                            if (strD.length() > 0) {
                                z19 = true;
                            } else {
                                z19 = false;
                            }
                            if (str.length() > 0) {
                            }
                            QLog.w("ShareActionViewModel", 1, "createFileAssistantContact invalid file assistant identity hasUin:" + z19 + " hasUid:" + (str.length() > 0));
                            sharePanelContactItemA = null;
                        } else {
                            sharePanelContactItemA = null;
                        }
                        if (sharePanelContactItemA == null) {
                            ShareActionViewModel shareActionViewModel8 = this.this$0;
                            ShareHandlerUtils shareHandlerUtils2 = ShareHandlerUtils.f359274a;
                            String string4 = BaseApplication.context.getString(R.string.ybb);
                            Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
                            shareHandlerUtils2.i(string4);
                            shareActionViewModel8.q2().postValue(null);
                            return Unit.INSTANCE;
                        }
                    } else {
                        sharePanelContactItem = null;
                    }
                    iVarH = this.$param.H();
                    if (iVarH != null) {
                        com.tencent.mobileqq.sharepanel.share.h.a(iVarH, this.$param, this.$item.a(), this.$item.g(), sharePanelContactItem, null, ShareActionViewModel.o2(this.this$0, this.$item.a()), 16, null);
                    }
                }
                sharePanelContactItem = sharePanelContactItemA;
                iVarH = this.$param.H();
                if (iVarH != null) {
                    com.tencent.mobileqq.sharepanel.share.h.a(iVarH, this.$param, this.$item.a(), this.$item.g(), sharePanelContactItem, null, ShareActionViewModel.o2(this.this$0, this.$item.a()), 16, null);
                }
            }
            this.L$0 = null;
            this.label = 4;
            if (DelayKt.delay(10L, this) == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else if (i16 == 3) {
            ResultKt.throwOnFailure(obj);
            zBooleanValue = ((Boolean) objA).booleanValue();
            QLog.d("ShareActionViewModel", 1, "handleChannelActionClick " + this.$item.a() + " intercept:" + zBooleanValue);
            if (zBooleanValue) {
                ShareActionViewModel shareActionViewModel9 = this.this$0;
                strD2 = this.$param.D();
                dVar2 = this.$item;
                IPatchRedirector iPatchRedirector8 = ShareActionViewModel.$redirector_;
                shareActionViewModel9.getClass();
                if (dVar2.b()) {
                    appRuntimePeekAppRuntime = MobileQQ.sMobileQQ.peekAppRuntime();
                    if (appRuntimePeekAppRuntime != null) {
                        currentAccountUin = appRuntimePeekAppRuntime.getCurrentAccountUin();
                    } else {
                        currentAccountUin = null;
                    }
                    if (currentAccountUin == null) {
                        currentAccountUin = "";
                    }
                    QQBeaconReport.report(currentAccountUin, "share_panel_biz_intercept_report", MapsKt.mapOf(TuplesKt.to("sceneId", strD2), TuplesKt.to("actionId", dVar2.a())));
                }
            }
            if (!zBooleanValue) {
                ShareActionViewModel shareActionViewModel10 = this.this$0;
                strA = this.$item.a();
                IPatchRedirector iPatchRedirector9 = ShareActionViewModel.$redirector_;
                shareActionViewModel10.getClass();
                if (com.tencent.mobileqq.sharepanel.share.e.f359183a.a(strA) != null) {
                    z16 = true;
                } else {
                    z16 = false;
                }
                if (!z16) {
                    QLog.e("ShareActionViewModel", 1, "handleChannelActionClick cannot found shareHandler, " + this.$item.a());
                    ShareHandlerUtils.f359274a.i("暂不支持当前操作");
                    this.this$0.q2().postValue(null);
                    return Unit.INSTANCE;
                }
                strA2 = this.$item.a();
                if (Intrinsics.areEqual(strA2, "mypc")) {
                    sharePanelContactItemA = SharePanelContactItem.f358742t.a();
                } else {
                    if (Intrinsics.areEqual(strA2, "file_assistant")) {
                        this.this$0.getClass();
                        cVarResolveNewFileAssistantTarget = ((IFileAssistantNodeIdentityApi) QRoute.api(IFileAssistantNodeIdentityApi.class)).resolveNewFileAssistantTarget();
                        if (cVarResolveNewFileAssistantTarget != null) {
                            strD = cVarResolveNewFileAssistantTarget.d();
                            if (strD == null) {
                                lValueOf = Long.valueOf(cVarResolveNewFileAssistantTarget.c());
                                if (lValueOf.longValue() != 0) {
                                    z17 = true;
                                } else {
                                    z17 = false;
                                }
                                if (!z17) {
                                    lValueOf = null;
                                }
                                if (lValueOf != null) {
                                    strD = lValueOf.toString();
                                } else {
                                    strD = null;
                                }
                                if (strD == null) {
                                    strD = "";
                                }
                            } else {
                                if (strD.length() > 0) {
                                    z26 = true;
                                } else {
                                    z26 = false;
                                }
                                if (!z26) {
                                    strD = null;
                                }
                                if (strD == null) {
                                    lValueOf = Long.valueOf(cVarResolveNewFileAssistantTarget.c());
                                    if (lValueOf.longValue() != 0) {
                                        z17 = true;
                                    } else {
                                        z17 = false;
                                    }
                                    if (!z17) {
                                        lValueOf = null;
                                    }
                                    if (lValueOf != null) {
                                        strD = lValueOf.toString();
                                    } else {
                                        strD = null;
                                    }
                                    if (strD == null) {
                                        strD = "";
                                    }
                                }
                            }
                            String strB3 = cVarResolveNewFileAssistantTarget.b();
                            str = strB3 != null ? strB3 : "";
                            if (strD.length() == 0) {
                                z18 = true;
                            } else {
                                z18 = false;
                            }
                            if (!z18) {
                                if (str.length() == 0) {
                                    z25 = true;
                                } else {
                                    z25 = false;
                                }
                                if (z25) {
                                    int iC3 = com.tencent.nt.adapter.session.c.c(cVarResolveNewFileAssistantTarget.a());
                                    String string5 = BaseApplication.context.getString(R.string._2yb_res_0x7f123b56);
                                    Intrinsics.checkNotNullExpressionValue(string5, "getString(...)");
                                    SharePanelContactItem sharePanelContactItem4 = new SharePanelContactItem(strD, iC3, string5);
                                    sharePanelContactItem4.x(str);
                                    sharePanelContactItem4.t(cVarResolveNewFileAssistantTarget.a());
                                    sharePanelContactItemA = sharePanelContactItem4;
                                }
                            }
                            if (strD.length() > 0) {
                                z19 = true;
                            } else {
                                z19 = false;
                            }
                            QLog.w("ShareActionViewModel", 1, "createFileAssistantContact invalid file assistant identity hasUin:" + z19 + " hasUid:" + (str.length() > 0));
                            sharePanelContactItemA = null;
                        } else {
                            sharePanelContactItemA = null;
                        }
                        if (sharePanelContactItemA == null) {
                            ShareActionViewModel shareActionViewModel11 = this.this$0;
                            ShareHandlerUtils shareHandlerUtils3 = ShareHandlerUtils.f359274a;
                            String string6 = BaseApplication.context.getString(R.string.ybb);
                            Intrinsics.checkNotNullExpressionValue(string6, "getString(...)");
                            shareHandlerUtils3.i(string6);
                            shareActionViewModel11.q2().postValue(null);
                            return Unit.INSTANCE;
                        }
                    } else {
                        sharePanelContactItem = null;
                    }
                    iVarH = this.$param.H();
                    if (iVarH != null) {
                        com.tencent.mobileqq.sharepanel.share.h.a(iVarH, this.$param, this.$item.a(), this.$item.g(), sharePanelContactItem, null, ShareActionViewModel.o2(this.this$0, this.$item.a()), 16, null);
                    }
                }
                sharePanelContactItem = sharePanelContactItemA;
                iVarH = this.$param.H();
                if (iVarH != null) {
                    com.tencent.mobileqq.sharepanel.share.h.a(iVarH, this.$param, this.$item.a(), this.$item.g(), sharePanelContactItem, null, ShareActionViewModel.o2(this.this$0, this.$item.a()), 16, null);
                }
            }
            this.L$0 = null;
            this.label = 4;
            if (DelayKt.delay(10L, this) == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i16 != 4) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
        }
        this.this$0.q2().postValue(null);
        return Unit.INSTANCE;
        if (!((Boolean) objA).booleanValue()) {
            QLog.d("ShareActionViewModel", 1, "handleChannelActionClick share confirm rejected");
            return Unit.INSTANCE;
        }
        this.this$0.p2().postValue(null);
        this.L$0 = coroutineScope;
        this.label = 2;
        if (DelayKt.delay(100L, this) == coroutine_suspended) {
            return coroutine_suspended;
        }
        if (Intrinsics.areEqual(this.$item.a(), "qqfriend")) {
        }
        ShareActionViewModel shareActionViewModel12 = this.this$0;
        sharePanelParam = this.$param;
        dVar = this.$item;
        this.L$0 = coroutineScope;
        this.label = 3;
        IPatchRedirector iPatchRedirector10 = ShareActionViewModel.$redirector_;
        shareActionViewModel12.getClass();
        aVarB = sharePanelParam.b();
        if (aVarB != null) {
            final CancellableContinuation<? super Boolean> cancellableContinuationImpl3 = new CancellableContinuationImpl(IntrinsicsKt.intercepted(this), 1);
            cancellableContinuationImpl3.initCancellability();
            function1 = new Function1<Boolean, Unit>(cancellableContinuationImpl3) { // from class: com.tencent.mobileqq.sharepanel.action.ShareActionViewModel$interceptActionClick$2$callback$1
                static IPatchRedirector $redirector_;
                final /* synthetic */ CancellableContinuation<Boolean> $continuation;

                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                /* JADX WARN: Multi-variable type inference failed */
                {
                    super(1);
                    this.$continuation = cancellableContinuationImpl3;
                    IPatchRedirector iPatchRedirector11 = $redirector_;
                    if (iPatchRedirector11 == null || !iPatchRedirector11.hasPatch((short) 1)) {
                        return;
                    }
                    iPatchRedirector11.redirect((short) 1, (Object) this, (Object) cancellableContinuationImpl3);
                }

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(Boolean bool) {
                    invoke(bool.booleanValue());
                    return Unit.INSTANCE;
                }

                public final void invoke(boolean z27) {
                    IPatchRedirector iPatchRedirector11 = $redirector_;
                    if (iPatchRedirector11 != null && iPatchRedirector11.hasPatch((short) 2)) {
                        iPatchRedirector11.redirect((short) 2, (Object) this, z27);
                        return;
                    }
                    CancellableContinuation<Boolean> cancellableContinuation = this.$continuation;
                    Boolean boolValueOf = Boolean.valueOf(z27);
                    if (cancellableContinuation.isActive()) {
                        cancellableContinuation.resumeWith(Result.m495constructorimpl(boolValueOf));
                        return;
                    }
                    QLog.d("ShareActionViewModel", 1, "handleChannelClick resume error: " + z27);
                }
            };
            if (dVar instanceof ShareChannelItem) {
                aVarB.b(((ShareChannelItem) dVar).n(), function1);
            } else {
                aVarB.a(dVar.a(), function1);
            }
            objA = cancellableContinuationImpl3.getResult();
            if (objA == IntrinsicsKt.getCOROUTINE_SUSPENDED()) {
                DebugProbesKt.probeCoroutineSuspended(this);
            }
        } else {
            if (dVar instanceof ShareChannelItem) {
                dVarC2 = sharePanelParam.c();
                if (dVarC2 != null) {
                    zInterceptActionClick = dVarC2.interceptChannelClick(((ShareChannelItem) dVar).n());
                } else {
                    zInterceptActionClick = false;
                }
            } else {
                dVarC = sharePanelParam.c();
                if (dVarC != null) {
                    zInterceptActionClick = dVarC.interceptActionClick(dVar.a());
                } else {
                    zInterceptActionClick = false;
                }
            }
            objA = Boxing.boxBoolean(zInterceptActionClick);
        }
        if (objA == coroutine_suspended) {
            return coroutine_suspended;
        }
        zBooleanValue = ((Boolean) objA).booleanValue();
        QLog.d("ShareActionViewModel", 1, "handleChannelActionClick " + this.$item.a() + " intercept:" + zBooleanValue);
        if (zBooleanValue) {
            ShareActionViewModel shareActionViewModel13 = this.this$0;
            strD2 = this.$param.D();
            dVar2 = this.$item;
            IPatchRedirector iPatchRedirector11 = ShareActionViewModel.$redirector_;
            shareActionViewModel13.getClass();
            if (dVar2.b()) {
                appRuntimePeekAppRuntime = MobileQQ.sMobileQQ.peekAppRuntime();
                if (appRuntimePeekAppRuntime != null) {
                    currentAccountUin = appRuntimePeekAppRuntime.getCurrentAccountUin();
                } else {
                    currentAccountUin = null;
                }
                if (currentAccountUin == null) {
                    currentAccountUin = "";
                }
                QQBeaconReport.report(currentAccountUin, "share_panel_biz_intercept_report", MapsKt.mapOf(TuplesKt.to("sceneId", strD2), TuplesKt.to("actionId", dVar2.a())));
            }
        }
        if (!zBooleanValue) {
            ShareActionViewModel shareActionViewModel14 = this.this$0;
            strA = this.$item.a();
            IPatchRedirector iPatchRedirector12 = ShareActionViewModel.$redirector_;
            shareActionViewModel14.getClass();
            if (com.tencent.mobileqq.sharepanel.share.e.f359183a.a(strA) != null) {
                z16 = true;
            } else {
                z16 = false;
            }
            if (!z16) {
                QLog.e("ShareActionViewModel", 1, "handleChannelActionClick cannot found shareHandler, " + this.$item.a());
                ShareHandlerUtils.f359274a.i("暂不支持当前操作");
                this.this$0.q2().postValue(null);
                return Unit.INSTANCE;
            }
            strA2 = this.$item.a();
            if (Intrinsics.areEqual(strA2, "mypc")) {
                sharePanelContactItemA = SharePanelContactItem.f358742t.a();
            } else {
                if (Intrinsics.areEqual(strA2, "file_assistant")) {
                    this.this$0.getClass();
                    cVarResolveNewFileAssistantTarget = ((IFileAssistantNodeIdentityApi) QRoute.api(IFileAssistantNodeIdentityApi.class)).resolveNewFileAssistantTarget();
                    if (cVarResolveNewFileAssistantTarget != null) {
                        strD = cVarResolveNewFileAssistantTarget.d();
                        if (strD == null) {
                            lValueOf = Long.valueOf(cVarResolveNewFileAssistantTarget.c());
                            if (lValueOf.longValue() != 0) {
                                z17 = true;
                            } else {
                                z17 = false;
                            }
                            if (!z17) {
                                lValueOf = null;
                            }
                            if (lValueOf != null) {
                                strD = lValueOf.toString();
                            } else {
                                strD = null;
                            }
                            if (strD == null) {
                                strD = "";
                            }
                        } else {
                            if (strD.length() > 0) {
                                z26 = true;
                            } else {
                                z26 = false;
                            }
                            if (!z26) {
                                strD = null;
                            }
                            if (strD == null) {
                                lValueOf = Long.valueOf(cVarResolveNewFileAssistantTarget.c());
                                if (lValueOf.longValue() != 0) {
                                    z17 = true;
                                } else {
                                    z17 = false;
                                }
                                if (!z17) {
                                    lValueOf = null;
                                }
                                if (lValueOf != null) {
                                    strD = lValueOf.toString();
                                } else {
                                    strD = null;
                                }
                                if (strD == null) {
                                    strD = "";
                                }
                            }
                        }
                        String strB4 = cVarResolveNewFileAssistantTarget.b();
                        if (strB4 != null) {
                        }
                        if (strD.length() == 0) {
                            z18 = true;
                        } else {
                            z18 = false;
                        }
                        if (!z18) {
                            if (str.length() == 0) {
                                z25 = true;
                            } else {
                                z25 = false;
                            }
                            if (z25) {
                                int iC4 = com.tencent.nt.adapter.session.c.c(cVarResolveNewFileAssistantTarget.a());
                                String string7 = BaseApplication.context.getString(R.string._2yb_res_0x7f123b56);
                                Intrinsics.checkNotNullExpressionValue(string7, "getString(...)");
                                SharePanelContactItem sharePanelContactItem5 = new SharePanelContactItem(strD, iC4, string7);
                                sharePanelContactItem5.x(str);
                                sharePanelContactItem5.t(cVarResolveNewFileAssistantTarget.a());
                                sharePanelContactItemA = sharePanelContactItem5;
                            }
                        }
                        if (strD.length() > 0) {
                            z19 = true;
                        } else {
                            z19 = false;
                        }
                        if (str.length() > 0) {
                        }
                        QLog.w("ShareActionViewModel", 1, "createFileAssistantContact invalid file assistant identity hasUin:" + z19 + " hasUid:" + (str.length() > 0));
                        sharePanelContactItemA = null;
                    } else {
                        sharePanelContactItemA = null;
                    }
                    if (sharePanelContactItemA == null) {
                        ShareActionViewModel shareActionViewModel15 = this.this$0;
                        ShareHandlerUtils shareHandlerUtils4 = ShareHandlerUtils.f359274a;
                        String string8 = BaseApplication.context.getString(R.string.ybb);
                        Intrinsics.checkNotNullExpressionValue(string8, "getString(...)");
                        shareHandlerUtils4.i(string8);
                        shareActionViewModel15.q2().postValue(null);
                        return Unit.INSTANCE;
                    }
                } else {
                    sharePanelContactItem = null;
                }
                iVarH = this.$param.H();
                if (iVarH != null) {
                    com.tencent.mobileqq.sharepanel.share.h.a(iVarH, this.$param, this.$item.a(), this.$item.g(), sharePanelContactItem, null, ShareActionViewModel.o2(this.this$0, this.$item.a()), 16, null);
                }
            }
            sharePanelContactItem = sharePanelContactItemA;
            iVarH = this.$param.H();
            if (iVarH != null) {
                com.tencent.mobileqq.sharepanel.share.h.a(iVarH, this.$param, this.$item.a(), this.$item.g(), sharePanelContactItem, null, ShareActionViewModel.o2(this.this$0, this.$item.a()), 16, null);
            }
        }
        this.L$0 = null;
        this.label = 4;
        if (DelayKt.delay(10L, this) == coroutine_suspended) {
            return coroutine_suspended;
        }
        this.this$0.q2().postValue(null);
        return Unit.INSTANCE;
    }

    @Override // kotlin.jvm.functions.Function2
    @Nullable
    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method and merged with bridge method [inline-methods] */
    public final Object mo4invoke(@NotNull CoroutineScope coroutineScope, @Nullable Continuation<? super Unit> continuation) {
        IPatchRedirector iPatchRedirector = $redirector_;
        return (iPatchRedirector == null || !iPatchRedirector.hasPatch((short) 4)) ? ((ShareActionViewModel$handleChannelActionClick$1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE) : iPatchRedirector.redirect((short) 4, (Object) this, (Object) coroutineScope, (Object) continuation);
    }
}
