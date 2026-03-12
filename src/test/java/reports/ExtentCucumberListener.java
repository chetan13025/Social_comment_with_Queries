package reports;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.*;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ExtentCucumberListener implements ConcurrentEventListener {

    private static final Map<String, ExtentTest> featureTestMap = new ConcurrentHashMap<>();
    private static final ThreadLocal<ExtentTest> scenarioNode = new ThreadLocal<>();

    private long startTime; // Track test start
    private long endTime;   // Track test end

    public static ExtentTest getCurrentScenario() {
        return scenarioNode.get();
    }

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestRunStarted.class, this::onTestRunStarted);
        publisher.registerHandlerFor(TestCaseStarted.class, this::onTestCaseStarted);
        publisher.registerHandlerFor(TestStepFinished.class, this::onTestStepFinished);
        publisher.registerHandlerFor(TestCaseFinished.class, this::onTestCaseFinished);
        publisher.registerHandlerFor(TestRunFinished.class, this::onTestRunFinished);
    }

    private void onTestRunStarted(TestRunStarted event) {
        startTime = System.currentTimeMillis();
    }

    private void onTestCaseStarted(TestCaseStarted event) {
        String featurePath = event.getTestCase().getUri().getPath();
        String featureName = extractFeatureName(featurePath);
        String scenarioName = event.getTestCase().getName();

        // Get first tag for grouping
        final String tagName;
        if (!event.getTestCase().getTags().isEmpty()) {
            tagName = event.getTestCase().getTags().iterator().next().replace("@", "");
        } else {
            tagName = "Other";
        }

        ExtentReports extent = ExtentManager.getInstance();

        // Create or reuse feature group based on tag
        ExtentTest featureTest = featureTestMap.computeIfAbsent(tagName, fn ->
                extent.createTest(tagName)
        );

        ExtentTest scenario = featureTest.createNode(scenarioName);
        scenarioNode.set(scenario);
    }

    private void onTestStepFinished(TestStepFinished event) {
        Result result = event.getResult();
        String stepText = getStepText(event.getTestStep());
        ExtentTest scen = scenarioNode.get();

        if (scen == null) return;

        if (result.getStatus() == Status.PASSED) {
            scen.pass(stepText);
        } else if (result.getStatus() == Status.FAILED) {
            Throwable err = result.getError();
            scen.fail(stepText + " : " + (err != null ? err.getMessage() : "No exception"));
        } else {
            scen.skip(stepText);
        }
    }

    private void onTestCaseFinished(TestCaseFinished event) {
        scenarioNode.remove();
    }

    private void onTestRunFinished(TestRunFinished event) {
        endTime = System.currentTimeMillis();
        long totalTimeMillis = endTime - startTime;
        String formattedTime = formatDuration(totalTimeMillis);

        // Append total time to each tag header (like summary line)
        ExtentReports extent = ExtentManager.getInstance();
        for (ExtentTest tagTest : featureTestMap.values()) {
            tagTest.info("🕒 Total time: " + formattedTime);
        }

        ExtentManager.flushReports();
    }

    private String extractFeatureName(String featurePath) {
        if (featurePath == null) return "UnknownFeature";
        String[] parts = featurePath.replace("\\", "/").split("/");
        String file = parts[parts.length - 1];
        if (file.endsWith(".feature")) {
            return file.substring(0, file.length() - ".feature".length());
        }
        return file;
    }

    private String getStepText(TestStep step) {
        if (step instanceof PickleStepTestStep) {
            return ((PickleStepTestStep) step).getStep().getText();
        } else {
            return step.getCodeLocation();
        }
    }

    private String formatDuration(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        return String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60);
    }
    public static void log(String text) {
        ExtentTest test = scenarioNode.get();
        if (test != null) {
            test.info("<pre>" + escapeHtml(text) + "</pre>");
        } else {
            // optional: fallback to stdout so you don't lose logs
            System.out.println("[Extent] (no current scenario) " + text);
        }
    }

    /**
     * Attach named text artifact to current scenario.
     */
    public static void attach(String name, String text) {
        ExtentTest test = scenarioNode.get();
        if (test != null) {
            test.info("<b>" + escapeHtml(name) + "</b><pre>" + escapeHtml(text) + "</pre>");
        } else {
            System.out.println("[Extent] (no current scenario) " + name + ":\n" + text);
        }
    }

    // small helper to escape HTML characters
    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}