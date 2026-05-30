package com.middlegames.shkbot;

public interface HeartbeatListener {

	void heartbeat();

	void heartbeatMissed();

	void connectionLost();

	void connectionRestored();
}