///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// */
//package congregare.congregare.utilitarios;
//
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import java.io.IOException;
//
///**
// *
// * @author atdan
// */
//@WebServlet("/login-test")
//public class LoginTestServlet extends HttpServlet {
//
//    @Override
//    protected void doGet(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//
//        response.setContentType("text/plain");
//
//        String usuario = request.getParameter("usuario");
//        String senha = request.getParameter("senha");
//
//        if (usuario == null || senha == null) {
//            response.getWriter().println("Informe ?usuario=xxx&senha=yyy");
//            return;
//        }
//
//        try {
//            request.login(usuario, senha);
//            response.getWriter().println("Login OK!");
//            response.getWriter().println("UserPrincipal: " + request.getUserPrincipal());
//            response.getWriter().println("Role ADMINISTRADOR? " + request.isUserInRole("ADMINISTRADOR"));
//        } catch (Exception e) {
//            response.getWriter().println("Login falhou: " + e.getMessage());
//            e.printStackTrace(response.getWriter());
//        }
//    }
//}