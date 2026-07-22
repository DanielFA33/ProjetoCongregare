///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// */
//package com.br.congregare.DatabaseBootstrap;
//
//import jakarta.annotation.PostConstruct;
//import jakarta.ejb.Singleton;
//import jakarta.ejb.Startup;
//import jakarta.ejb.TransactionAttribute;
//import jakarta.ejb.TransactionAttributeType;
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.PersistenceContext;
//
///**
// *
// * @author atdan
// */
//@Singleton
//@Startup
//@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
//public class DatabaseBootstrap {
//
//    @PersistenceContext
//    private EntityManager em;
//
//@PostConstruct
//public void init() {
//    em.createNativeQuery(
//        "CREATE TABLE IF NOT EXISTS usuario (" +
//        " id BIGSERIAL PRIMARY KEY," +
//        " username VARCHAR(100) UNIQUE NOT NULL," +
//        " senha VARCHAR(255) NOT NULL" +
//        ")"
//    ).executeUpdate();
//}
//
//}
