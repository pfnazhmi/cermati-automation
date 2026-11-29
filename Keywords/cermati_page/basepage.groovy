package cermati_page
import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.checkpoint.Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows

import internal.GlobalVariable
import com.kms.katalon.core.testobject.ConditionType

public class basepage {
	 protected TestObject createTestObject(String xpath) {
        TestObject object = new TestObject()
        object.addProperty('xpath', ConditionType.EQUALS, xpath)
        return object
    }
	protected String findFirstAvailableXpath(String... xpaths) {
		for (String xpath : xpaths) {
			TestObject tempObj = new TestObject("temp").addProperty("xpath", ConditionType.EQUALS, xpath)
			if (WebUI.verifyElementPresent(tempObj, 2, FailureHandling.OPTIONAL)) {
				return xpath
			}
		}
		return xpaths[0]
	}
}
