package demo;
// Selenium waits
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

// Java time
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;


import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    /*
     * TODO: Write your tests here with testng @Test annotation. 
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */

     
    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @Test
    public void testCase01() throws Exception {
    
        Wrappers wrappers = new Wrappers(driver);
         System.out.println("print");
          System.out.println("print");
           System.out.println("print");
            System.out.println("print");
        ArrayList<HashMap<String, Object>> teamData = new ArrayList<>();
    
        wrappers.openURL("https://www.scrapethissite.com/pages/");
        wrappers.click(By.xpath("//a[contains(text(),'Hockey Teams')]"));
    

    
        int pagesToScrape = 4;
    
        for (int page = 0; page < pagesToScrape; page++) {
        
    
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table/tbody/tr")));
    
          
            List<WebElement> rows = driver.findElements(By.xpath("//table/tbody/tr"));
    
            for (WebElement row : rows) {
    
                List<WebElement> cols = row.findElements(By.tagName("td"));
    
                if (cols.size() < 6) {
                    continue;
                }
    
                double winPercent = Double.parseDouble(cols.get(5).getText());
    
                if (winPercent < 0.40) {
    
                    HashMap<String, Object> map = new HashMap<>();
                    map.put("epochTime", Instant.now().getEpochSecond());
                    map.put("teamName", cols.get(0).getText());
                    map.put("year", cols.get(1).getText());
                    map.put("winPercent", winPercent);
                    map.put("image", "");
    
                    teamData.add(map);
                }
            }
    
            
            if (page < pagesToScrape - 1) {
                WebDriverWait wait1 = new WebDriverWait(driver, Duration.ofSeconds(10));
wait1.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@aria-label='Next']")));
                wrappers.click(By.xpath("//a[@aria-label='Next']"));
        // wrappers.sleep(2000); 
       
            }
        }
    
   
        File outputDir = new File("output");
        if (!outputDir.exists()) {
            outputDir.mkdir();
        }
    
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    
        File file = new File("output/hockey-team-data.json");
        mapper.writeValue(file, teamData);
    
        Assert.assertTrue(file.exists() && file.length() > 0);
    }
    @Test
    public void testCase02() throws Exception {
    
        Wrappers wrappers = new Wrappers(driver);
        ArrayList<HashMap<String, Object>> movieData = new ArrayList<>();
    
        wrappers.openURL("https://www.scrapethissite.com/pages/");
    
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    
      
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(),'Oscar Winning Films')]"))).click();
    
  
        List<WebElement> years = driver.findElements(By.cssSelector(".year-link"));
    
        for (int i = 0; i < years.size(); i++) {
    
           
            years = driver.findElements(By.cssSelector(".year-link"));
            WebElement yearElement = years.get(i);
    
            String year = yearElement.getText();
    
            
            wait.until(ExpectedConditions.elementToBeClickable(yearElement)).click();
    
            List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//table/tbody/tr")));
    
            int count = 0;
    
            for (WebElement row : rows) {
    
                if (count == 5) break;
    
                List<WebElement> cols = row.findElements(By.tagName("td"));
                if (cols.size() < 4) continue;
    
                HashMap<String, Object> map = new HashMap<>();
                map.put("epochTime", Instant.now().getEpochSecond());
                map.put("year", year);
                map.put("title", cols.get(0).getText());
                map.put("nominations", cols.get(1).getText());
                map.put("awards", cols.get(2).getText());
    
                boolean isWinner = row.getAttribute("class").contains("winner");
                map.put("isWinner", isWinner);
    
                movieData.add(map);
                count++;
            }
    
            
            wrappers.openURL("https://www.scrapethissite.com/pages/");
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(),'Oscar Winning Films')]"))).click();
        }
    
     
        File outputDir = new File("output");
        if (!outputDir.exists()) {
            outputDir.mkdir();
        }
    
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    
        File file = new File("output/oscar-winner-data.json");
        mapper.writeValue(file, movieData);
    
        Assert.assertTrue(file.exists() && file.length() > 0);
    }
    
    
   @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }
}