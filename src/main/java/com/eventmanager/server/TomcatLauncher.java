package com.eventmanager.server;

import com.eventmanager.config.AppConfig;
import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Embedded Apache Tomcat 10.1 launcher for running the Jakarta Servlet 6 + JSP application locally.
 */
public class TomcatLauncher {
    public static void main(String[] args) throws Exception {
        AppConfig config = AppConfig.getInstance();
        int port = config.getAppPort();
        String contextPath = config.getContextPath();

        String webappDir = new File("src/main/webapp").getAbsolutePath();
        Path classesDir = Path.of("target/classes").toAbsolutePath();
        if (!Files.isDirectory(classesDir)) {
            throw new IllegalStateException("Compiled classes not found at " + classesDir + ". Run 'mvn compile' first.");
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.getConnector();

        Path tempBase = Files.createTempDirectory("tomcat-eventflow-");
        tomcat.setBaseDir(tempBase.toAbsolutePath().toString());

        Context ctx = tomcat.addWebapp(contextPath, webappDir);
        ctx.setParentClassLoader(TomcatLauncher.class.getClassLoader());
        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(
                resources, "/WEB-INF/classes", classesDir.toString(), "/"));
        ctx.setResources(resources);

        System.out.println("============================================================");
        System.out.println(" Online Event Management System (Apache Tomcat 10.1)");
        System.out.println(" URL: http://localhost:" + port + (contextPath.isEmpty() ? "/" : contextPath));
        System.out.println(" DB : " + config.getDbUrl());
        System.out.println("============================================================");

        tomcat.start();
        tomcat.getServer().await();
    }
}
