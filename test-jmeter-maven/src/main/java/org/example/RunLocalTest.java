package org.example;

import org.apache.jmeter.control.LoopController;
import org.apache.jmeter.engine.StandardJMeterEngine;
import org.apache.jmeter.protocol.http.sampler.HTTPSamplerProxy;
import org.apache.jmeter.reporters.ResultCollector;
import org.apache.jmeter.reporters.Summariser;
import org.apache.jmeter.testelement.TestPlan;
import org.apache.jmeter.threads.ThreadGroup;
import org.apache.jmeter.util.JMeterUtils;
import org.apache.jorphan.collections.HashTree;

import java.io.File;

public class RunLocalTest {

    public static void main(String[] args) throws Exception {
        // --- Test Scenario Runner ---
        // This main method will now run a series of performance test scenarios.
        // Each scenario will call the runTest() method with a different configuration.

        System.out.println("================================================================================");
        System.out.println("=                    STARTING JMETER PERFORMANCE TEST SUITE                    =");
        System.out.println("================================================================================");

        // Scenario 1: A single user to establish a baseline.
        runTest(1, 1);

        // Scenario 2: 10 users starting over 10 seconds (a gentle load).
        runTest(10, 10);

        // Scenario 3: 50 users starting over 10 seconds (a moderate load).
        runTest(50, 10);

        // Scenario 4: 100 users starting all at once (a "spike test" to check for sudden load).
        runTest(100, 0);

        System.out.println("================================================================================");
        System.out.println("=                     PERFORMANCE TEST SUITE FINISHED                          =");
        System.out.println("================================================================================");
        System.exit(0);
    }

    /**
     * Runs a single JMeter performance test with a given user load.
     * @param numberOfUsers The number of virtual users to simulate.
     * @param rampUpSeconds The time in seconds to start all users.
     */
    public static void runTest(int numberOfUsers, int rampUpSeconds) throws Exception {

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("  Running Test Scenario: %d Users, %d Second Ramp-Up%n", numberOfUsers, rampUpSeconds);
        System.out.println("--------------------------------------------------------------------------------");


        // --- 1. JMeter Engine Setup ---
        File jmeterHome = new File("/Users/deepakdas/Downloads/apache-jmeter-5.6.3");
        if (!jmeterHome.exists()) {
            throw new RuntimeException("JMeter home directory not found. Please update the path.");
        }
        File jmeterProperties = new File(jmeterHome.getPath() + "/bin/jmeter.properties");

        StandardJMeterEngine jmeter = new StandardJMeterEngine();
        JMeterUtils.loadJMeterProperties(jmeterProperties.getPath());
        JMeterUtils.setJMeterHome(jmeterHome.getPath());
        JMeterUtils.initLocale();

        // --- 2. Create the HTTP Sampler ---
        HTTPSamplerProxy httpSampler = new HTTPSamplerProxy();
        httpSampler.setDomain("127.0.0.1");
        httpSampler.setPort(7002);
        httpSampler.setPath("/");
        httpSampler.setMethod("GET");
        httpSampler.setProtocol("http");
        httpSampler.setName("GET Request to Local App");

        // --- 3. Create a Loop Controller ---
        LoopController loopController = new LoopController();
        loopController.setLoops(5); // Each user will now run the request 5 times
        loopController.setFirst(true);
        loopController.initialize();

        // --- 4. Create a Thread Group (Users) ---
        ThreadGroup threadGroup = new ThreadGroup();
        threadGroup.setName(numberOfUsers + " Test Users");
        threadGroup.setNumThreads(numberOfUsers); // Set from method parameter
        threadGroup.setRampUp(rampUpSeconds);     // Set from method parameter
        threadGroup.setSamplerController(loopController);

        // --- 5. Create the Test Plan ---
        TestPlan testPlan = new TestPlan("Test Plan for " + numberOfUsers + " Users");

        // --- 6. Build the Test Plan structure (HashTree) ---
        org.apache.jorphan.collections.ListedHashTree testPlanTree = new org.apache.jorphan.collections.ListedHashTree();
        HashTree threadGroupTree = testPlanTree.add(testPlan, threadGroup);
        threadGroupTree.add(httpSampler);

        // --- 7. Add a Listener to see results ---
        // The Summariser will print statistics to the console.
        String summaryName = "summary_" + numberOfUsers + "_users";
        Summariser summer = new Summariser(summaryName);
        ResultCollector logger = new ResultCollector(summer);

        // We can also save detailed results to a unique file for each run
        String logFile = "test-results-" + numberOfUsers + "-users.jtl";
        logger.setFilename(logFile);
        testPlanTree.add(testPlan, logger);

        // --- 8. Configure and run the test ---
        System.out.println("Starting test...");
        jmeter.configure(testPlanTree);
        jmeter.run();

        System.out.println("Test finished. Results are in " + logFile);
        // A brief pause to let the summariser finish printing to the console
        Thread.sleep(1000);
    }
}
