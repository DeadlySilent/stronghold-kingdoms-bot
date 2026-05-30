package com.middlegames.shkbot;

import static com.middlegames.shkbot.SHK.LOG;

import java.util.ArrayList;
import java.util.List;


/**
 * Abstract botting strategy.
 *
 * @author Middle Gamer (middlegamer)
 */
public abstract class AbstractStrategy implements Strategy, HeartbeatListener {

	/**
	 * Strategy listeners.
	 */
	private List<StrategyListener> listeners = new ArrayList<>();

	/**
	 * All villages.
	 */
	private List<Village> villages = null;

	/**
	 * Scouts assigned to villages.
	 */
	private List<Scout> scouts = new ArrayList<>();

	/**
	 * Merchants assigned to villages.
	 */
	private List<Merchant> merchants = new ArrayList<>();

	/**
	 * Is strategy running.
	 */
	private boolean running = false;

	/**
	 * Heartbeat for connection monitoring.
	 */
	private Heartbeat heartbeat = null;

	public AbstractStrategy() {
		villages = Villages.all();
		for (Village v : villages) {
			scouts.add(new Scout(v));
			merchants.add(new Merchant(v));
		}
		heartbeat = new Heartbeat();
		heartbeat.addHeartbeatListener(this);
	}

	public void addStrategyListener(StrategyListener l) {
		listeners.add(l);
	}

	public boolean removeStrategyListener(StrategyListener l) {
		return listeners.remove(l);
	}

	public StrategyListener[] getStrategyListeners() {
		return listeners.toArray(new StrategyListener[listeners.size()]);
	}

	public List<Village> getVillages() {
		return villages;
	}

	public List<Merchant> getMerchants() {
		return merchants;
	}

	public List<Scout> getScouts() {
		return scouts;
	}

	private void waitForSHK() {
		int attempts = 0;
		while (!SHK.isOpen()) {
			attempts++;
			Consol.info("Waiting for SHK window to be open (attempt " + attempts + ")");
			if (attempts > 12) {
				LOG.error("Timeout waiting for SHK window after 60 seconds");
				throw new RuntimeException("Timeout waiting for SHK window");
			}
			if (SHK.isConnectionError()) {
				LOG.warn("Connection error detected while waiting for SHK");
				SHK.closeConnectionError();
			}
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new RuntimeException("Interrupted while waiting for SHK", e);
			}
		}
	}

	@Override
	public void run() {
		waitForSHK();
		running = true;
		heartbeat.start();
		for (StrategyListener l : listeners) {
			l.startPerformed();
		}

		int connectionErrorCount = 0;
		final int maxConnectionErrors = 5;

		do {
			try {
				start();
				break;
			} catch (SHKConnectionErrorException e) {
				connectionErrorCount++;
				LOG.warn("Connection error detected (" + connectionErrorCount + "/" + maxConnectionErrors + "): " + e.getMessage());

				if (connectionErrorCount >= maxConnectionErrors) {
					LOG.error("Max connection error limit reached (" + maxConnectionErrors + "). Stopping strategy.");
					running = false;
					break;
				}

				boolean reconnected = SHK.reconnect();
				if (reconnected) {
					Consol.info("Reconnection successful, resuming strategy...");
				} else {
					Consol.error("Reconnection failed, will retry...");
				}
			} catch (SHKPopupHangException e) {
				LOG.warn("Popup hang detected: " + e.getMessage());
			} catch (SHKException e) {
				Consol.error("SHK exception!", e);
				running = false;
				break;
			}
		} while (running);
		running = false;
		heartbeat.stop();
	}

	public boolean isRunning() {
		return running;
	}

	public void stop() {
		this.running = false;
		heartbeat.stop();
		for (StrategyListener l : listeners) {
			l.stopPerformed();
		}
	}

	@Override
	public String toString() {
		return getName();
	}

	@Override
	public void heartbeat() {
	}

	@Override
	public void heartbeatMissed() {
	}

	@Override
	public void connectionLost() {
		Consol.error("Connection lost - attempting to reconnect...");
		boolean reconnected = SHK.reconnect();
		if (reconnected) {
			Consol.info("Reconnection successful after connection loss");
		} else {
			Consol.error("Failed to reconnect after connection loss");
		}
	}

	@Override
	public void connectionRestored() {
		Consol.info("Connection restored");
	}

	public Heartbeat getHeartbeat() {
		return heartbeat;
	}
}