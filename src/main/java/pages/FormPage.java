package pages;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import utils.AndroidActions;

import java.time.Duration;

public class FormPage extends AndroidActions {
    AndroidDriver driver;

    public FormPage(AndroidDriver driver) {

        super(driver);
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
    }

    @AndroidFindBy(id = "android:id/text1")
    private WebElement countryDropdown;

    @AndroidFindBy(id = "com.androidsample.generalstore:id/nameField")
    private WebElement nameField;

    @AndroidFindBy(id = "com.androidsample.generalstore:id/radioFemale")
    private WebElement femaleOption;

    @AndroidFindBy(id = "com.androidsample.generalstore:id/radioMale")
    private WebElement maleOption;

    @AndroidFindBy(id = "com.androidsample.generalstore:id/btnLetsShop")
    private WebElement shopButton;

    @AndroidFindBy(xpath = "(//android.widget.Toast)[1]")
    private WebElement toastMessage;


    public void selectCountry(String countryName) {
        countryDropdown.click();
        scrollToText(countryName);
        driver.findElement(By.xpath("//android.widget.TextView[@text='" + countryName + "']")).click();
    }

    public void setNameField(String name) {
        
        nameField.clear();
        if (name != null && !name.isEmpty()) {
            nameField.sendKeys(name);
            driver.hideKeyboard();
        }
    }

    public void setGender(String gender) {
        if (gender.equalsIgnoreCase("female")) {

            femaleOption.click();
        } else {
            maleOption.click();
        }
    }

    public ProductCataloguePage submitForm() {

        shopButton.click();
        return new ProductCataloguePage(driver);
    }

    public String submitFormExpectingToastError() {

        shopButton.click();
        return toastMessage.getAttribute("name");
    }
}
