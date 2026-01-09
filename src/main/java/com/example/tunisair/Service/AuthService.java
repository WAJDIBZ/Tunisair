package com.example.tunisair.Service;

import com.example.tunisair.DAO.AgentProgrammationDAO;
import com.example.tunisair.Model.AgentProgrammation;
import com.example.tunisair.Util.PasswordUtil;

public class AuthService {
    private final AgentProgrammationDAO dao = new AgentProgrammationDAO();


    public AgentProgrammation login(String email, String plainPassword) {
        try {
            AgentProgrammation agent = dao.trouverParEmail(email);
            if (agent != null) {
                // Hash  mot de passe
                String hashedInput = PasswordUtil.hashSHA256(plainPassword);

                if (hashedInput.equals(agent.getPasswordHash())) {
                    return agent;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
