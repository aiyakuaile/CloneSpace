package com.aiyakuaile.clonespace.engine.fake.service;

import android.app.job.JobInfo;
import android.content.Context;
import android.os.IBinder;

import java.lang.reflect.Method;

import android.content.ComponentName;

import black.android.app.job.BRIJobSchedulerStub;
import black.android.app.job.BRJobInfo;
import black.android.os.BRServiceManager;
import com.aiyakuaile.clonespace.engine.proxy.ProxyManifest;
import com.aiyakuaile.clonespace.engine.CloneSpaceCore;
import com.aiyakuaile.clonespace.engine.app.BActivityThread;
import com.aiyakuaile.clonespace.engine.fake.hook.BinderInvocationStub;
import com.aiyakuaile.clonespace.engine.fake.hook.MethodHook;
import com.aiyakuaile.clonespace.engine.fake.hook.ProxyMethod;
import com.aiyakuaile.clonespace.engine.fake.hook.ProxyMethods;
import com.aiyakuaile.clonespace.engine.utils.Slog;
import com.aiyakuaile.clonespace.engine.utils.UIDSpoofingHelper;


public class IJobServiceProxy extends BinderInvocationStub {
    public static final String TAG = "JobServiceStub";

    public IJobServiceProxy() {
        super(BRServiceManager.get().getService(Context.JOB_SCHEDULER_SERVICE));
    }

    @Override
    protected Object getWho() {
        IBinder jobScheduler = BRServiceManager.get().getService("jobscheduler");
        return BRIJobSchedulerStub.get().asInterface(jobScheduler);
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
        replaceSystemService(Context.JOB_SCHEDULER_SERVICE);
    }

    @ProxyMethods({"schedule", "scheduleAsPackage"})
    public static class Schedule extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            try {
                
                if (args == null || args.length == 0) {
                    Slog.w(TAG, "Schedule: No arguments provided, returning RESULT_FAILURE");
                    return 0; 
                }
                
                if (args[0] == null) {
                    Slog.w(TAG, "Schedule: args[0] is null, returning RESULT_FAILURE");
                    return 0; 
                }
                
                if (!(args[0] instanceof JobInfo)) {
                    Slog.w(TAG, "Schedule: args[0] is not JobInfo: " + args[0].getClass().getSimpleName());
                    
                    return handleNonJobInfoSchedule(who, method, args);
                }
                
                JobInfo jobInfo = (JobInfo) args[0];
                Slog.d(TAG, "Schedule: Processing JobInfo for package: " + jobInfo.getService().getPackageName());
                
                
                try {
                    JobInfo proxyJobInfo = CloneSpaceCore.getBJobManager().schedule(jobInfo);
                    if (proxyJobInfo != null) {
                        ensureHostService(proxyJobInfo);
                        args[0] = proxyJobInfo;
                        rewriteJobArgs(args);
                        Slog.d(TAG, "Schedule: Successfully created proxy JobInfo");
                        return method.invoke(who, args);
                    }
                } catch (Exception e) {
                    Slog.w(TAG, "Schedule: CloneSpace job manager failed, trying system fallback", e);
                }
                
                
                return scheduleWithUIDSpoofing(who, method, args, jobInfo);
                
            } catch (Exception e) {
                Slog.e(TAG, "Schedule: Error processing job", e);
                
                
                if (isUIDValidationError(e)) {
                    Slog.w(TAG, "UID validation failed for job scheduling, returning RESULT_FAILURE: " + e.getCause().getMessage());
                    return 0; 
                }
                
                
                Slog.w(TAG, "Schedule: returning RESULT_FAILURE instead of raw fallback");
                return 0;
            }
        }
        
        
        private Object handleNonJobInfoSchedule(Object who, Method method, Object[] args) throws Throwable {
            // Variants whose first arg is not the JobInfo (package-first
            // or AsPackage forms) used to be forwarded untouched, and the
            // system rejected them: "uid cannot schedule job in
            // com.google.android.youtube". Rewrite every JobInfo and
            // guest-package argument wherever it sits; if there is no
            // JobInfo at all, fail soft instead of forwarding raw.
            try {
                if (!rewriteJobArgs(args)) {
                    Slog.w(TAG, "Schedule: no JobInfo in args, returning RESULT_FAILURE");
                    return 0;
                }
                return method.invoke(who, args);
            } catch (Exception e) {
                Slog.w(TAG, "Schedule: Failed to handle non-JobInfo schedule", e);
                return 0;
            }
        }
        
        
        private Object scheduleWithUIDSpoofing(Object who, Method method, Object[] args, JobInfo jobInfo) throws Throwable {
            try {
                
                String targetPackage = jobInfo.getService().getPackageName();
                Slog.d(TAG, "Schedule: Attempting UID spoofing for package: " + targetPackage);
                
                
                UIDSpoofingHelper.logUIDInfo("job_schedule", targetPackage);
                
                
                if (UIDSpoofingHelper.needsUIDSpoofing("job_schedule", targetPackage)) {
                    Slog.d(TAG, "Schedule: UID spoofing needed, attempting to bypass validation");
                    
                    
                    
                    ensureHostService(jobInfo);
                    return method.invoke(who, args);
                } else {
                    ensureHostService(jobInfo);
                    rewriteJobArgs(args);
                    return method.invoke(who, args);
                }
                
            } catch (Exception e) {
                Slog.w(TAG, "Schedule: UID spoofing failed", e);
                return 0; 
            }
        }
        
        
        private JobInfo createMinimalJobInfo(String workId) {
            try {
                
                
                Slog.d(TAG, "Schedule: Creating minimal JobInfo for work ID: " + workId);
                return null; 
            } catch (Exception e) {
                Slog.w(TAG, "Schedule: Failed to create minimal JobInfo", e);
                return null;
            }
        }
        
        
        private boolean isUIDValidationError(Exception e) {
            if (e.getCause() instanceof IllegalArgumentException) {
                String message = e.getCause().getMessage();
                return message != null && message.contains("cannot schedule job");
            }
            
            if (e.getCause() instanceof android.os.RemoteException) {
                String message = e.getCause().getMessage();
                return message != null && message.contains("cannot schedule job");
            }
            
            return false;
        }
    }

    @ProxyMethod("cancel")
    public static class Cancel extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            try {
                // Variants: cancel(int) and cancel(String packageName, int).
                for (int i = 0; i < args.length; i++) {
                    if (args[i] instanceof String) {
                        args[i] = CloneSpaceCore.getHostPkg();
                    } else if (args[i] instanceof Integer) {
                        args[i] = CloneSpaceCore.getBJobManager()
                                .cancel(BActivityThread.getAppConfig().processName, (Integer) args[i]);
                    }
                }
                return method.invoke(who, args);
            } catch (Exception e) {
                Slog.e(TAG, "Cancel: Error canceling job", e);
                return method.invoke(who, args);
            }
        }
    }

    @ProxyMethod("cancelAll")
    public static class CancelAll extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            try {
                CloneSpaceCore.getBJobManager().cancelAll(BActivityThread.getAppConfig().processName);
                return method.invoke(who, args);
            } catch (Exception e) {
                Slog.e(TAG, "CancelAll: Error canceling all jobs", e);
                return method.invoke(who, args);
            }
        }
    }

    @ProxyMethods({"enqueue", "enqueueAsPackage"})
    public static class Enqueue extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            try {
                
                if (args == null || args.length == 0) {
                    Slog.w(TAG, "Enqueue: No arguments provided, returning RESULT_FAILURE");
                    return 0; 
                }
                
                if (args[0] == null) {
                    Slog.w(TAG, "Enqueue: args[0] is null, returning RESULT_FAILURE");
                    return 0; 
                }
                
                if (!(args[0] instanceof JobInfo)) {
                    Slog.w(TAG, "Enqueue: args[0] is not JobInfo: " + args[0].getClass().getSimpleName());
                    
                    return handleNonJobInfoEnqueue(who, method, args);
                }
                
                JobInfo jobInfo = (JobInfo) args[0];
                Slog.d(TAG, "Enqueue: Processing JobInfo for package: " + jobInfo.getService().getPackageName());
                
                
                try {
                    JobInfo proxyJobInfo = CloneSpaceCore.getBJobManager().schedule(jobInfo);
                    if (proxyJobInfo != null) {
                        ensureHostService(proxyJobInfo);
                        args[0] = proxyJobInfo;
                        rewriteJobArgs(args);
                        Slog.d(TAG, "Enqueue: Successfully created proxy JobInfo");
                        return method.invoke(who, args);
                    }
                } catch (Exception e) {
                    Slog.w(TAG, "Enqueue: CloneSpace job manager failed, trying system fallback", e);
                }
                
                
                return enqueueWithUIDSpoofing(who, method, args, jobInfo);
                
            } catch (Exception e) {
                Slog.e(TAG, "Enqueue: Error processing job", e);
                
                
                if (isUIDValidationError(e)) {
                    Slog.w(TAG, "UID validation failed for job enqueuing, returning RESULT_FAILURE: " + e.getCause().getMessage());
                    return 0; 
                }
                
                
                Slog.w(TAG, "Enqueue: returning RESULT_FAILURE instead of raw fallback");
                return 0;
            }
        }
        
        
        private Object handleNonJobInfoEnqueue(Object who, Method method, Object[] args) throws Throwable {
            // Variants whose first arg is not the JobInfo (package-first
            // or AsPackage forms) used to be forwarded untouched, and the
            // system rejected them: "uid cannot schedule job in
            // com.google.android.youtube". Rewrite every JobInfo and
            // guest-package argument wherever it sits; if there is no
            // JobInfo at all, fail soft instead of forwarding raw.
            try {
                if (!rewriteJobArgs(args)) {
                    Slog.w(TAG, "Enqueue: no JobInfo in args, returning RESULT_FAILURE");
                    return 0;
                }
                return method.invoke(who, args);
            } catch (Exception e) {
                Slog.w(TAG, "Enqueue: Failed to handle non-JobInfo enqueue", e);
                return 0;
            }
        }
        
        
        private Object enqueueWithUIDSpoofing(Object who, Method method, Object[] args, JobInfo jobInfo) throws Throwable {
            try {
                
                String targetPackage = jobInfo.getService().getPackageName();
                Slog.d(TAG, "Enqueue: Attempting UID spoofing for package: " + targetPackage);
                
                
                UIDSpoofingHelper.logUIDInfo("job_enqueue", targetPackage);
                
                
                if (UIDSpoofingHelper.needsUIDSpoofing("job_enqueue", targetPackage)) {
                    Slog.d(TAG, "Enqueue: UID spoofing needed, attempting to bypass validation");
                    
                    
                    
                    ensureHostService(jobInfo);
                    return method.invoke(who, args);
                } else {
                    ensureHostService(jobInfo);
                    rewriteJobArgs(args);
                    return method.invoke(who, args);
                }
                
            } catch (Exception e) {
                Slog.w(TAG, "Enqueue: UID spoofing failed", e);
                return 0; 
            }
        }
        
        
        private JobInfo createMinimalJobInfo(String workId) {
            try {
                
                
                Slog.d(TAG, "Enqueue: Creating minimal JobInfo for work ID: " + workId);
                return null; 
            } catch (Exception e) {
                Slog.w(TAG, "Enqueue: Failed to create minimal JobInfo", e);
                return null;
            }
        }
        
        
        private boolean isUIDValidationError(Exception e) {
            if (e.getCause() instanceof IllegalArgumentException) {
                String message = e.getCause().getMessage();
                return message != null && message.contains("cannot schedule job");
            }
            
            if (e.getCause() instanceof android.os.RemoteException) {
                String message = e.getCause().getMessage();
                return message != null && message.contains("cannot schedule job");
            }
            
            return false;
        }
    }

    @ProxyMethod("getPendingJob")
    public static class GetPendingJob extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            // Signature variants carry guest package name; system only
            // knows jobs under the host package.
            for (int i = 0; i < args.length; i++) {
                if (args[i] instanceof String) {
                    args[i] = CloneSpaceCore.getHostPkg();
                }
            }
            try {
                return method.invoke(who, args);
            } catch (java.lang.reflect.InvocationTargetException e) {
                if (e.getCause() instanceof SecurityException
                        || e.getCause() instanceof IllegalArgumentException) {
                    return null;
                }
                throw e;
            }
        }
    }

    @ProxyMethod("getAllPendingJobs")
    public static class GetAllPendingJobs extends GetPendingJob {
    }

    /**
     * System JobScheduler validates job service package against calling
     * uid: a guest package (e.g. com.google.android.youtube) is rejected
     * with "uid cannot schedule job in ...". BJobManager normally rewrites
     * to the host proxy service, but returns the job unchanged when the
     * guest service does not resolve in the space — rewrite here as the
     * last line so the job is at least accepted under the host package.
     */
    /**
     * Rewrite every JobInfo service and guest-package string in args to
     * the host. Returns true if a JobInfo was present.
     */
    static boolean rewriteJobArgs(Object[] args) {
        boolean found = false;
        if (args == null) {
            return false;
        }
        String guestPkg = null;
        try {
            guestPkg = CloneSpaceCore.getAppPackageName();
        } catch (Throwable ignored) {
        }
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof JobInfo) {
                ensureHostService((JobInfo) args[i]);
                found = true;
            } else if (guestPkg != null && guestPkg.equals(args[i])) {
                args[i] = CloneSpaceCore.getHostPkg();
            }
        }
        return found;
    }

    static void ensureHostService(JobInfo jobInfo) {
        try {
            ComponentName service = jobInfo.getService();
            if (service != null && !CloneSpaceCore.getHostPkg().equals(service.getPackageName())) {
                BRJobInfo.get(jobInfo)._set_service(new ComponentName(
                        CloneSpaceCore.getHostPkg(),
                        ProxyManifest.getProxyJobService(BActivityThread.getAppPid())));
            }
        } catch (Throwable t) {
            Slog.w(TAG, "ensureHostService failed", t);
        }
    }

    @Override
    public boolean isBadEnv() {
        return false;
    }
}
