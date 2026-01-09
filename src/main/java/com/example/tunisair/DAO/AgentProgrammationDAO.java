package com.example.tunisair.DAO;

import com.example.tunisair.Model.AgentProgrammation;
import com.example.tunisair.Util.ConnexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


public class AgentProgrammationDAO {

    private final Connection conn = ConnexionDB.getInstance();


    public AgentProgrammation trouverParEmail(String email) throws Exception {
        String sql = "SELECT id, username, email, password_hash, role, created_at "
                + "FROM users WHERE email = ? AND role = 'AGENT'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Dans AgentProgrammationDAO.java, juste après rs.next()
                    System.out.println("DEBUG DAO → trouvé Agent id=" + rs.getString("id")
                            + ", email=" + rs.getString("email")
                            + ", password_hash=" + rs.getString("password_hash")
                            + ", role=" + rs.getString("role"));

                    AgentProgrammation agent = new AgentProgrammation();
                    agent.setId(rs.getString("id"));
                    agent.setUsername(rs.getString("username"));
                    agent.setEmail(rs.getString("email"));
                    agent.setPasswordHash(rs.getString("password_hash"));
                    agent.setRole(rs.getString("role"));
                    agent.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    return agent;
                }
            }
        }
        return null;
    }

}
