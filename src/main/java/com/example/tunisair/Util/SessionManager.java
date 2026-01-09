package com.example.tunisair.Util;

import com.example.tunisair.Model.AgentProgrammation;

public class SessionManager {
    private static AgentProgrammation currentAgent;

    private SessionManager() { }

    public static void setCurrentAgent(AgentProgrammation agent) {
        currentAgent = agent;
    }

    public static AgentProgrammation getCurrentAgent() {
        return currentAgent;
    }

    public static boolean isLoggedIn() {
        return currentAgent != null;
    }

    public static void clear() {
        currentAgent = null;
    }
}
