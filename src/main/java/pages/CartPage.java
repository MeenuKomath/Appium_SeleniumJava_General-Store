package pages;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import utils.AndroidActions;

import java.time.Duration;
import java.util.List;
import java.util.Set;

public class CartPage extends AndroidActions {
    AndroidDriver driver;

    public CartPage(AndroidDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
    }

    @AndroidFindBy(id = "com.androidsample.generalstore:id/productPrice")
    private List<WebElement> productPrices;

    @AndroidFindBy(id = "com.androidsample.generalstore:id/totalAmountLbl")
    private WebElement totalAmountLabel;

    @AndroidFindBy(id = "com.androidsample.generalstore:id/termsButton")
    private WebElement termsButton;

    @AndroidFindBy(id = "com.androidsample.generalstore:id/alertTitle")
    private WebElement alertTitle;

    @AndroidFindBy(id = "android:id/button1")
    private WebElement closeTermsButton;

    @AndroidFindBy(className = "android.widget.CheckBox")
    private WebElement termsCheckBox;

    @AndroidFindBy(id = "com.androidsample.generalstore:id/btnProceed")
    private WebElement proceedButton;

    public double getProductsSum() {
        double sum = 0;
        for (WebElement priceElement : productPrices) {
            String amountText = priceElement.getText().substring(1);
            sum += Double.parseDouble(amountText);
        }
        return sum;
    }

    public double getDisplayedTotalAmount() {
        String totalText = totalAmountLabel.getText().substring(1).trim();
        return Double.parseDouble(totalText);
    }

    public String verifyTermsAndConditionsPopup() {
        longPressAction(termsButton);
        String popupHeader = alertTitle.getText();
        closeTermsButton.click();
        return popupHeader;
    }

    public void acceptTermsAndProceed() throws InterruptedException {
        termsCheckBox.click();
        proceedButton.click();
        Thread.sleep(6000); // Allows WebView context to load
    }

    public void searchInWebViewAndReturn(String query) throws InterruptedException {
        Set<String> contexts = driver.getContextHandles();
        for (String contextName : contexts) {
            if (contextName.contains("WEBVIEW")) {
                driver.context(contextName);
                break;
            }
        }

        WebElement searchBox = driver.findElement(By.cssSelector("[name='q']"));
        searchBox.sendKeys(query);
        searchBox.sendKeys(Keys.ENTER);
        Thread.sleep(2000);

        driver.pressKey(new KeyEvent(AndroidKey.BACK));
        driver.context("NATIVE_APP");
    }
}
