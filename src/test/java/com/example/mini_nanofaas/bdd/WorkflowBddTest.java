package com.example.mini_nanofaas.bdd;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.example.mini_nanofaas.bdd")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty")
public class WorkflowBddTest {
    /*
    è il punto di ingresso che dice a Gradle/IntelliJ "esegui il motore cucumber, cerca i file
    .feature nel classpath e collega il codice di glue nel package X.
     */

    // ./gradlew test --tests "*WorkflowBddTest"
}
