package com.solwebp.upn.backend;

import java.sql.Connection;
import java.sql.DriverManager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

	public static void main(String[] args) {
		// 🔥 PRUEBA DE CONEXIÓN ORACLE (ANTES DE SPRING BOOT)
        try {
            String url = "jdbc:oracle:thin:@jhordancloud_high?TNS_ADMIN=D:/wallet";
            String user = "ADMIN";
            String pass = "proyect@Sistemasoluciones8";

            Connection conn = DriverManager.getConnection(url, user, pass);

            System.out.println("✅ CONEXIÓN EXITOSA A ORACLE");

            conn.close();

        } catch (Exception e) {
            System.out.println("❌ ERROR DE CONEXIÓN:");
            e.printStackTrace();
        }
		SpringApplication.run(BackendApplication.class, args);

	}

}
