import files.File;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class FileTest {
    public final String SIZE_EXCEPTION = "Wrong size";
    public final String NAME_EXCEPTION = "Wrong name";
    public final String SPACE_STRING = " ";
    public final String FILE_PATH_STRING = "@D:\\JDK-intellij-downloader-info.txt";
    public final String CONTENT_STRING = "Some text";
    public final String EMPTY_STRING = "";
    public final String SPECIAL_CHARS_STRING = "file@name#123.txt";
    public final String LONG_CONTENT = "This is a very long content string for testing purposes";

    /* ПРОВАЙДЕР */
    @DataProvider(name = "filesData")
    public Object[][] setFileList(){
        return new Object[][] { 
            {new File(FILE_PATH_STRING, CONTENT_STRING), FILE_PATH_STRING, CONTENT_STRING},
            {new File(SPACE_STRING, SPACE_STRING), SPACE_STRING, SPACE_STRING},
            {new File(EMPTY_STRING, EMPTY_STRING), EMPTY_STRING, EMPTY_STRING},
            {new File(SPECIAL_CHARS_STRING, LONG_CONTENT), SPECIAL_CHARS_STRING, LONG_CONTENT}
        };
    }

    /* Тестируем получение размера */
    @Test(dataProvider = "filesData")
    public void testGetSize(File newFile, String name, String content) {
        double expectedSize = content.length() / 2.0;
        Assert.assertEquals(newFile.getSize(), expectedSize, SIZE_EXCEPTION);
    }

    /* Тестируем получение имени */
    @Test(dataProvider = "filesData")
    public void testGetFilename(File newFile, String name, String content) {
        Assert.assertEquals(newFile.getFilename(), name, NAME_EXCEPTION);
    }

    /* ДОПОЛНИТЕЛЬНЫЕ ТЕСТЫ */
    
    // Тест 1: Проверка размера для пустого контента
    @Test
    public void testGetSizeWithEmptyContent() {
        File file = new File("test.txt", "");
        Assert.assertEquals(file.getSize(), 0.0, SIZE_EXCEPTION);
    }
    
    // Тест 2: Проверка размера для нечетного количества символов
    @Test
    public void testGetSizeWithOddLengthContent() {
        File file = new File("test.txt", "abc");
        Assert.assertEquals(file.getSize(), 1.5, SIZE_EXCEPTION);
    }
    
    // Тест 3: Проверка обработки null значений
    @Test
    public void testFileWithNullValues() {
        File file = new File(null, null);
        Assert.assertNull(file.getFilename());
        Assert.assertEquals(file.getSize(), 0.0, SIZE_EXCEPTION);
    }
}