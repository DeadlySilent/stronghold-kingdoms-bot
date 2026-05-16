package com.middlegames.shkbot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class Heartbeat {

	public static final long DEFAULT_INTERVAL_MS = 30000;
	public static final long DEFAULT_TIMEOUT_MS = 5000;

	private final List<HeartbeatListener> listeners = new ArrayList<>();
	private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
	private ScheduledFuture<?> heartbeatTask;

	private long intervalMs = DEFAULT_INTERVAL_MS;
	private long timeoutMs = DEFAULT_TIMEOUT_MS;

	private boolean running = false;
	private boolean connected = true;
	private int missedCount = 0;

	public Heartbeat() {
	}

	public Heartbeat(long intervalMs, long timeoutMs) {
		this.intervalMs = intervalMs;
		this.timeoutMs = timeoutMs;
	}

	public void addHeartbeatListener(HeartbeatListener l) {
		listeners.add(l);
	}

	public boolean removeHeartbeatListener(HeartbeatListener l) {
		return listeners.remove(l);
	}

	public void start() {
		if (running) {
			throw new RuntimeException("Heartbeat already running");
		}
		running = true;
		connected = true;
		missedCount = 0;
		Consol.info("Heartbeat started with interval " + intervalMs + "ms");
		heartbeatTask = scheduler.scheduleAtFixedRate(new HeartbeatChecker(), intervalMs, intervalMs, TimeUnit.MILLISECONDS);
	}

	public void stop() {
		if (!running) {
			return;
		}
		running = false;
		if (heartbeatTask != null) {
			heartbeatTask.cancel(false);
		}
		Consol.info("Heartbeat stopped");
	}

	public boolean isRunning() {
		return running;
	}

	public long getIntervalMs() {
		return intervalMs;
	}

	public void setIntervalMs(long intervalMs) {
		this.intervalMs = intervalMs;
	}

	public long getTimeoutMs() {
		return timeoutMs;
	}

	public void setTimeoutMs(long timeoutMs) {
		this.timeoutMs = timeoutMs;
	}

	private class HeartbeatChecker implements Runnable {
		@Override
		public void run() {
			try {
				boolean isOpen = SHK.isOpen();
				if (isOpen) {
					if (!connected) {
						connected = true;
						fireConnectionRestored();
					}
					if (missedCount > 0) {
						missedCount = 0;
					}
					fireHeartbeat();
				} else {
					missedCount++;
					fireHeartbeatMissed();
					if (missedCount >= 3) {
						connected = false;
						fireConnectionLost();
					}
				}
			} catch (Exception e) {
				Consol.error("Heartbeat check failed", e);
				missedCount++;
				fireHeartbeatMissed();
			}
		}
	}

	private void fireHeartbeat() {
		for (HeartbeatListener l : listeners) {
			l.heartbeat();
		}
	}

	private void fireHeartbeatMissed() {
		for (HeartbeatListener l : listeners) {
			l.heartbeatMissed();
		}
	}

	private void fireConnectionLost() {
		Consol.error("Connection lost - SHK window not detected");
		for (HeartbeatListener l : listeners) {
			l.connectionLost();
		}
	}

	private void fireConnectionRestored() {
		Consol.info("Connection restored - SHK window detected");
		for (HeartbeatListener l : listeners) {
			l.connectionRestored();
		}
	}

	public void shutdown() {
		stop();
		scheduler.shutdown();
	}
}