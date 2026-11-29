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

public class cermati extends basepage {
	
	private TestObject getInvestasiMenu() {
		return createTestObject("//*[@id='investments']")
	}
	private TestObject getButtonByText(String text) {
	    return createTestObject(findFirstAvailableXpath(
	        "(//button[contains(normalize-space(), '${text}')])[1]",
	        "(//a[contains(normalize-space(), '${text}')])[1]"
	    ))
	}
	private TestObject getInvestmentButton(String label) {
		return createTestObject("//div[.//h4[contains(normalize-space(), '${label}')]]/button[contains(normalize-space(), 'Buka')]")
	}
	private TestObject getText(String label) {
		return createTestObject(findFirstAvailableXpath(
			"//h1[contains(text(), '${label}')]",
			"//h2[contains(text(), '${label}')]",
			"//h3[contains(text(), '${label}')]",
			"//h4[contains(text(), '${label}')]",
			"//div[contains(text(), '${label}')]",
			"//span[contains(text(), '${label}')]"
		))
	}
	private TestObject getSearchField(String placeholder) {
		return createTestObject("//input[contains(@placeholder, '${placeholder}')]")
	}
	private TestObject getGrafik() {
		return createTestObject("//div[@role='button' and .//i[contains(@class, 'fa-chevron-down')]]")
	}
	private TestObject getHargaBeliSaatIniValue() {
		return createTestObject(findFirstAvailableXpath(
			"//*[contains(normalize-space(), 'Harga Beli Saat Ini')]/following::*[contains(text(), 'Rp')][1]",
			"//*[contains(normalize-space(), 'Harga Beli Saat Ini')]/parent::*/*[last()]",
			"//*[contains(normalize-space(), 'Harga Beli Saat Ini')]/ancestor::*[self::div or self::section][1]//*[contains(text(), 'Rp')][last()]"
		))
	}
	private TestObject getGrafikDropdown() {
		return createTestObject(findFirstAvailableXpath(
			"//div[contains(@class, 'bordered') and .//*[contains(normalize-space(), 'NAV/Unit')]]",
			"//div[@role='button' and .//*[contains(normalize-space(), 'NAV/Unit')]]",
			"//*[contains(normalize-space(), 'NAV/Unit')]/ancestor::div[contains(@class, 'bordered') or @role='button'][1]",
			"//div[contains(@class, 'bordered') and .//i[contains(@class, 'chevron') or contains(@class, 'arrow')]]"
		))
	}

	private TestObject getPopupOption(String option) {
		return createTestObject(findFirstAvailableXpath(
			"//div[@role='button' and .//*[contains(normalize-space(), '${option}')]]",
			"//*[self::div or self::li or self::button or self::span][contains(normalize-space(), '${option}') and not(ancestor::*[contains(@class, 'bordered')])]"
		))
	}
	//method
	public void openWebCermati() {
		WebUI.openBrowser('')
		WebUI.maximizeWindow()
		WebUI.navigateToUrl(GlobalVariable.URL_CERMATI)
		WebUI.waitForPageLoad(30)
	}
	public void inputSearch(String placeholder, String keyword) {
		WebUI.setText(getSearchField(placeholder), keyword)
	}
	public void clickInvestmentType(String investment) {
		try {
			WebUI.click(getInvestasiMenu())
			WebUI.verifyElementVisible(getButtonByText("Buka"))
			WebUI.click(getInvestmentButton(investment))
		} catch (e) {
			e.printStackTrace()
		}
	}
	public void pickGrafikReksaDana(String time) {
		TestObject timeBtn = getButtonByText(time)
		WebUI.waitForElementVisible(timeBtn, 5)
		WebUI.click(timeBtn)
	}
	public void sortingPasarUang(String investment, String reksaDana, String time) {
		try {
			clickInvestmentType(investment)
			WebUI.verifyElementVisible(getText("Solusi Investasi Reksa Dana"))
			WebUI.scrollToElement(getText("Pilihan Investasi Reksa Dana"), 2)
			WebUI.click(getButtonByText("Lihat Kategori"))
			WebUI.verifyElementVisible(getText("Jenis Reksa Dana"))
			WebUI.click(getButtonByText("Lihat Semua"))
			WebUI.verifyElementVisible(getText("List Reksa Dana"))
			inputSearch("Cari Reksa Dana", reksaDana)
			WebUI.click(getButtonByText(reksaDana))
			WebUI.verifyElementVisible(getText(reksaDana))
			pickGrafikReksaDana(time)
		} catch (e) {
			e.printStackTrace()
		}

	}

	public BigDecimal getCurrentGoldBuyPrice() {
		WebUI.waitForElementVisible(getText("Harga Beli Saat Ini"), 15)
		TestObject priceObj = getHargaBeliSaatIniValue()
		WebUI.waitForElementVisible(priceObj, 15)

		String rawPrice = WebUI.getText(priceObj).trim()
		WebUI.comment("Raw Harga Beli Saat Ini: ${rawPrice}")

		String mainPart = rawPrice.split(",")[0]
		String numericOnly = mainPart.replaceAll("[^0-9]", "")

		if (numericOnly.isEmpty()) {
			throw new IllegalStateException("Gagal mengekstrak nominal harga dari teks: '${rawPrice}'")
		}

		return new BigDecimal(numericOnly)
	}

	public void checkGoldPriceAboveTwoMillion(String investment = "Emas Digital") {
		try {
			clickInvestmentType(investment)
			WebUI.verifyElementVisible(getText("Harga Beli Saat Ini"))

			BigDecimal currentPrice = getCurrentGoldBuyPrice()
			BigDecimal threshold = new BigDecimal("2000000")

			String comparison = currentPrice.compareTo(threshold) > 0
				? "ABOVE (di atas) 2 million rupiah"
				: (currentPrice.compareTo(threshold) < 0
					? "BELOW (di bawah) 2 million rupiah"
					: "EQUAL TO (sama dengan) 2 million rupiah")

			String output = "Harga Beli Saat Ini: Rp ${currentPrice} -> ${comparison}"
			println(output)
			WebUI.comment(output)
		} catch (Exception e) {
			e.printStackTrace()
			throw e
		}
	}
	
}
