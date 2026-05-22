package runners;

import org.junit.AfterClass;
import org.junit.runner.RunWith;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
//import utils.EmailReportSender;
import utils.ReportUtils;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
//    		"src/test/resources/features/resourcegraph.feature",
//    		"src/test/resources/features/resourceregistries.feature",
//    		"src/test/resources/features/version.feature",
//    		"src/test/resources/features/tenant.feature",
//    		"src/test/resources/features/message.feature",
//    		"src/test/resources/features/attachment.feature",
//    		"src/test/resources/features/baseusermessage.feature",
//    		"src/test/resources/features/customelement.feature",
//    		"src/test/resources/features/customtag.feature",
    		"src/test/resources/features/customtemplate.feature",
//    		"src/test/resources/features/usercutomtemplate.feature",
//    		"src/test/resources/features/reaction.feature",
//    		"src/test/resources/features/userrecipient.feature",
    		},
    glue = {"Social_comments"},
    plugin = {"pretty", "reports.ExtentCucumberListener"},
    monochrome = true
)
public class EndtoEndRunner {
//	@AfterClass
//	public static void tearDown() {
//	    try {
//	        // You can change extension to .html or .pdf depending on your report
//	        String latest = ReportUtils.getLatestReportFile("target", ".html");
//	        System.out.println("Latest report file: " + latest);
//
//	        if (latest != null) {
//	            // change recipient(s) as needed (comma-separated accepted by InternetAddress.parse)
//	            EmailReportSender.sendReport("chetan.patil@dharbor.com", latest);
//	        } else {
//	            System.out.println("No report file found in target/ to send.");
//	        }
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	    }
//	}
	
//	@AfterClass
//	public static void tearDown() {
//	    try {
//	        // Optional: ask your Extent listener to flush if available so HTML is finalized
//	        try {
//	            // if you implemented a flush method on your listener/manager, call it:
//	            // reports.ExtentCucumberListener.flushReports();
//	        } catch (Throwable ignored) {}
//
//	        // Print the resolved latest file (debug)
//	        String latest = ReportUtils.getLatestReportFile("target", ".html");
//	        System.out.println("Latest report file : " + latest);
//
//	        // Read version stored earlier by VersionSteps
//	        String version = System.getProperty("detected.version", "").trim();
//
//	        // Call EmailReportSender which will find the latest HTML and include version in subject/body
//	        EmailReportSender.sendReport("chetan.patil@dharbor.com", version);
//
//	        System.out.println("Email triggered with version=" + version);
//
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	    }
//	}
//	
}