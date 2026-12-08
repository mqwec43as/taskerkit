String ENV_PATH = new File(getSourceFileInfo()).getParentFile().getParentFile().getAbsolutePath();
addClassPath(ENV_PATH);
importCommands("taskerkit");


import bsh.This;

importCommands("taskerkit.utils");
importCommands("taskerkit.sqlite");
importCommands("taskerkit.variable.saved");
importCommands("taskerkit.variable");
importCommands("taskerkit.variable.mode");
importCommands("taskerkit.variable.saving");
importCommands("taskerkit.variable.builtin");
importCommands("taskerkit.variable.eval");
importCommands("taskerkit.assist");
importCommands("view.material");
importCommands("view.utils");
importCommands("taskerkit.accessibility.main");
importCommands("taskerkit.accessibility.actions");
importCommands("taskerkit.accessibility.global");
importCommands("taskerkit.accessibility.config");
importCommands("taskerkit.task");
importCommands("taskerkit.action");
importCommands("taskerkit.data");
importCommands("actions.file");

import bsh.This;
import bsh.NameSpace;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.*;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicInteger;
import java.lang.reflect.Field;
import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import com.joaomgcd.taskerm.action.java.JavaCodeException;
import java.util.Collections;
import com.joaomgcd.taskerm.action.java.JavaCodeSceneV2Helper;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.Comparator;
import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.ThreadFactory;
import java.lang.Thread;
import java.lang.Runnable;
import java.util.Iterator;
import java.util.concurrent.RunnableScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor.DelayedWorkQueue;
import java.util.List;

try {
	This old = getTaskerKit();
	if (old != null) old.invokeMethod("remove", new Object[] { false });
} catch (e) {}

taskerKit() {
	This TOP = this;
	This KitDatabase;
	This TaskerVariableInfo;
	This SavedVariablesManager;
	This ModeManager;
	This ModeInfo;
	This SavedLogInfo;
	This TaskResultManager;
	This VariableEvaluator;
	This ViewControl;
	This assistBar;
	This TaskerJsonReader;
	This SimpleAndRegex;
	This BlockManager;
	This TaskernetManager;
	This KitInfo;
	This Preferences;
	This TaskVariableMonitor;
	This TaskerDataInfo;
	This KitUpdater;

	List views = Collections.synchronizedList(new ArrayList());
	Queue savingQueues = new ConcurrentLinkedQueue();
	This currentAction;

	String ENV_PATH;
	String LOG_FILE;
	JavaCodeSceneV2Helper latestTarget;
	boolean useDarkTheme = true;

	Handler mainHandler = new Handler(Looper.getMainLooper());

	ThreadFactory customThreadFactory = new ThreadFactory() {
		private AtomicInteger count = new AtomicInteger(0);
		public Thread newThread(Runnable r) {
			Thread thread = new Thread(r, "taskerKit_" + count.incrementAndGet());
			thread.setPriority(Thread.MAX_PRIORITY);
			return thread;
		}
	};

	ThreadPoolExecutor executor = new ThreadPoolExecutor(
		1, /* Core size */
		20, /* Max size */
		30, /* Idle timeout */
		TimeUnit.SECONDS, /* Timeout unit */
		new LinkedBlockingQueue(), /* Unbounded queue guarantees no tasks are dropped */
		Executors.defaultThreadFactory() /* Thread factory */
	);

	ScheduledThreadPoolExecutor scheduledExecutor = new ScheduledThreadPoolExecutor(2, customThreadFactory);
	scheduledExecutor.setMaximumPoolSize(20);
	scheduledExecutor.setKeepAliveTime(30, TimeUnit.SECONDS);
	scheduledExecutor.allowCoreThreadTimeOut(true);
	scheduledExecutor.setRemoveOnCancelPolicy(true);
	scheduledExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardOldestPolicy());


	void log(This target) {
		set();
		TOP.ModeManager.action(target.tasker);
		super.latestTarget = target.tasker;
	}

	void log() {
		log(this.caller);
	}

	void remove(boolean removeInstance) {
		if (KitDatabase != null) TOP.KitDatabase.close();
		executor.shutdownNow();
		scheduledExecutor.shutdownNow();
		clean();
		if (assistBar != null) assistBar.remove();
		if (removeInstance) {
			tasker.setJavaVariable(super.namespace.name, null);
		}
	}

	void setEnv(String envPath) {
		super.ENV_PATH = envPath;
		super.LOG_FILE = envPath + "/taskerkit/main.log";
		super.RES_PATH = envPath + "/taskerkit/res";
	}

	void execute(Runnable postRun) {
		executor.execute(postRun);
	}

	FutureTask submit(Runnable postRun) {
		return executor.submit(postRun);
	}

	FutureTask schedule(Runnable task, long delay) {
		return scheduledExecutor.schedule(task, delay, TimeUnit.MILLISECONDS);
	}

	FutureTask schedule(Runnable task, long delay, long period) {
		return scheduledExecutor.scheduleAtFixedRate(task, delay, period, TimeUnit.MILLISECONDS);
	}

	void cancelAllSchedules() {
		DelayedWorkQueue queue = scheduledExecutor.getQueue();
		Iterator iterator = queue.iterator();
		while (iterator.hasNext()) {
			RunnableScheduledFuture futureTask = (RunnableScheduledFuture) iterator.next();
			futureTask.cancel(true);
			iterator.remove();
		}
	}

	void post(Runnable postRun) {
		mainHandler.post(postRun);
	}

	void postDelayed(Runnable postRun, long delay) {
		mainHandler.postDelayed(postRun, delay);
	}

	void addView(This view) {
		views.add(view);
	}

	void removeView(This view) {
		views.add(view);
	}

	void clean() {
		if (views.isEmpty()) return;
		for (This overlay: views) {
			try {
				overlay.invokeMethod("remove", null);
			} catch (e) {}
		}
		views.clear();
	}

	void set() {
		this.interpreter.source(super.ENV_PATH + "/taskerKit/import.java");
	}

	/*
	 * Loop through savingQueues which is TaskerVariablesGroup
	 */
	void saveQueues() {
		synchronized (savingQueues) {
			This varsGroup;
			while ((varsGroup = (This) savingQueues.peek()) != null) {
				try {
					varsGroup.updateData();
					varsGroup.logAll(KitInfo.LogInfo.TYPE_DEFAULT);
					TaskVariableMonitor.check(varsGroup.getSource());
					savingQueues.poll();
				} catch(e) {
					log(e.getMessage(), TOP);
				}
			}
		}
		updateQueueMarker();
	}

	void updateQueueMarker() {
		tasker.setVariable(KitInfo.LOG_MARKER_VARIABLE, !savingQueues.isEmpty());
	}

	void addQueue(This varsGroup) {
		savingQueues.add(varsGroup);
		updateQueueMarker();
	}

	boolean isGlobalLogging() {
		return Preferences.read(KitInfo.KEY_GLOBAL_LOGGING, true);
	}

	void setGlobalLogging(boolean enabled) {
		Preferences.write(KitInfo.KEY_GLOBAL_LOGGING, enabled);
		if (enabled) {
			tasker.setJavaVariable(KitInfo.LOG_TOGGLE_JAVA_VARIABLE, 1);
		} else {
			tasker.setJavaVariable(KitInfo.LOG_TOGGLE_JAVA_VARIABLE, null);
		}
	}

	boolean isUsingPreRelease() {
		return Preferences.read(KitInfo.KEY_UPDATE_PRERELEASE, false);
	}

	boolean setUsePreRelease(boolean enabled) {
		Preferences.write(KitInfo.KEY_UPDATE_PRERELEASE, enabled);
		return isUsingPreRelease();
	}

	void update() {
		if (isUsingPreRelease()) {
			KitUpdater.updatePreRelease();
		} else {
			KitUpdater.update();
		}
	}

	void updatePreRelease() {
		KitUpdater.updatePreRelease();
	}

	return this;
}

taskerKit = taskerKit();
taskerKit.setEnv(ENV_PATH);
taskerKit.set();
This KitInfo = KitInfo();

try {
	KitInfo.checkIfSupported();
} catch (e) {
	tasker.showToast("Please update Tasker, preferably via dropbox link.\n\n" + e.getMessage(), "This version [" + KitInfo.taskerVersion() + "] is not supported");
	return;
}

taskerKit.KitInfo = KitInfo;
taskerKit.Preferences = Preferences(taskerKit.namespace.name);
taskerKit.KitDatabase = KitDatabase();
taskerKit.TaskerVariableInfo = TaskerVariableInfo();
taskerKit.SavedVariablesManager = SavedVariablesManager();
taskerKit.ModeManager = ModeManager();
taskerKit.ModeManager.refresh();
taskerKit.ModeInfo = ModeInfo();
taskerKit.TaskResultManager = TaskResultManager();
taskerKit.VariableEvaluator = VariableEvaluator();
taskerKit.TaskerJsonReader = TaskerJsonReader();
taskerKit.KitDatabase.getDatabase();
taskerKit.viewControl = ViewControl();
taskerKit.assistBar = TaskerKitBar(0.8, 0.8);
taskerKit.SimpleAndRegex = SimpleAndRegex();
taskerKit.BlockManager = BlockManager();
taskerKit.BlockManager.refresh();
taskerKit.TaskernetManager = TaskernetManager();
taskerKit.TaskVariableMonitor = TaskVariableMonitor();
taskerKit.TaskVariableMonitor.refresh();
taskerKit.TaskerDataInfo = TaskerDataInfo();
taskerKit.TaskerDataInfo.load();
taskerKit.KitUpdater = KitUpdater();
taskerKit.KitUpdater.setDirectoryPath(taskerKit.ENV_PATH);
tasker.setJavaVariable(taskerKit.namespace.name, taskerKit);
taskerKit.setGlobalLogging(taskerKit.isGlobalLogging());
tasker.sendCommand("taskerKit=:=start");

return "Start";