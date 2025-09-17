import exception.FileNameAlreadyExistsException;
import files.File;
import files.FileStorage;
import org.testng.Assert;
import org.testng.annotations.BeforeGroups;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.lang.reflect.Field;
import java.util.Arrays;

public class FileStorageTest {

    public final String MAX_SIZE_EXCEPTION = "DIFFERENT MAX SIZE";
    public final String NULL_FILE_EXCEPTION = "NULL FILE";
    public final String SPACE_STRING = " ";
    public final String FILE_PATH_STRING = "@D:\\JDK-intellij-downloader-info.txt";
    public final String CONTENT_STRING = "Some text";
    public final String REPEATED_STRING = "AA";
    public final String WRONG_SIZE_CONTENT_STRING = "TEXTtextTEXTtextTEXTtextTEXTtextTEXTtextTEXTtext" +
            "TEXTtextTEXTtextTEXTtextTEXTtextTEXTtext" +
            "TEXTtextTEXTtextTEXTtextTEXTtextTEXTtext" +
            "TEXTtextTEXTtextTEXTtextTEXTtextTEXTtext" +
            "TEXTtextTEXTtextTEXTtextTEXTtextTEXTtext";
    public final String TIC_TOC_TOE_STRING = "tictoctoe.game";
    public final String EMPTY_STRING = "";
    public final String NON_EXISTENT_FILE = "non_existent.file";

    public final int NEW_SIZE = 5;
    public final int TWENTY_ONE = 21;
    public final int FIFTY = 50; // Исправлено: положительное значение
    public final int ZERO = 0;
    public final int NEGATIVE_SIZE = -10;

    public FileStorage storage;

    @BeforeTest
    public void setUp() {
        storage = new FileStorage(NEW_SIZE);
    }

    /* Метод, выполняемый перед группами */
    @BeforeGroups(groups = "testExistFunction")
    public void setNewStorage() {
        storage = new FileStorage();
    }

    /* ПРОВАЙДЕРЫ */
    @DataProvider(name = "testSizeData")
    public Object[][] newData() {
        return new Object[][]{{TWENTY_ONE}, {FIFTY}, {ZERO}};
    }

    @DataProvider(name = "testFilesForStorage")
    public Object[][] newFiles() {
        return new Object[][] { 
            {new File(REPEATED_STRING, CONTENT_STRING)},
            {new File(SPACE_STRING, WRONG_SIZE_CONTENT_STRING)},
            {new File(FILE_PATH_STRING, CONTENT_STRING)},
            {new File(EMPTY_STRING, EMPTY_STRING)}
        };
    }

    @DataProvider(name = "testFilesForDelete")
    public Object[][] filesForDelete() {
        return new Object[][] { {REPEATED_STRING}, {TIC_TOC_TOE_STRING}, {EMPTY_STRING}};
    }

    @DataProvider(name = "nullExceptionTest")
    public Object[][] dataNullExceptionTest(){
        return new Object[][] { {new File(null, null)}, {null} };
    }

    @DataProvider(name = "testFileForException")
    public Object[][] newExceptionFile() {
        return new Object[][] { {new File(REPEATED_STRING, CONTENT_STRING)} };
    }

    @DataProvider(name = "testNegativeSize")
    public Object[][] negativeSizeData() {
        return new Object[][]{{NEGATIVE_SIZE}};
    }

    /* Тестирование конструктора – рефлексия */
    @Test(dataProvider = "testSizeData")
    public void testFileStorage(int size) {
        try {
            storage = new FileStorage(size);

            Field field = FileStorage.class.getDeclaredField("maxSize");
            field.setAccessible(true);
            Assert.assertEquals(field.getInt(storage), size, MAX_SIZE_EXCEPTION);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            Assert.fail("Exception during reflection test", e);
        }
    }

    /* Тестирование записи файла */
    @Test(dataProvider = "testFilesForStorage", groups = "testExistFunction")
    public void testWrite(File file) throws FileNameAlreadyExistsException {
        // Очищаем хранилище перед каждым тестом
        storage = new FileStorage(NEW_SIZE);
        Assert.assertTrue(storage.write(file));
    }
    /* Тестирование записи дублирующегося файла */
    @Test(dataProvider = "testFileForException", expectedExceptions = FileNameAlreadyExistsException.class)
    public void testWriteException(File file) throws FileNameAlreadyExistsException {
        storage.write(file); // Первая запись должна пройти успешно
        storage.write(file); // Вторая запись должна бросить исключение
    }

    /* Тестирование проверки существования файла */
    @Test(dataProvider = "testFilesForStorage", groups = "testExistFunction")
    public void testIsExists(File file) throws FileNameAlreadyExistsException {
        String name = file.getFilename();
        Assert.assertFalse(storage.isExists(name));
        storage.write(file);
        Assert.assertTrue(storage.isExists(name));
    }

    /* Тестирование удаления файла */
    @Test(dataProvider = "testFilesForDelete")
    public void testDelete(String fileName) throws FileNameAlreadyExistsException {
        // Сначала добавляем файл, потом пытаемся удалить
        File file = new File(fileName, "test content");
        storage.write(file);
        Assert.assertTrue(storage.delete(fileName));
        Assert.assertFalse(storage.isExists(fileName));
    }

    /* Тестирование получения файлов */
    @Test
    public void testGetFiles() throws FileNameAlreadyExistsException {
        storage = new FileStorage();
        File file1 = new File("test1.txt", "content1");
        File file2 = new File("test2.txt", "content2");
        
        storage.write(file1);
        storage.write(file2);
        
        File[] files = storage.getFiles();
        Assert.assertNotNull(files);
        Assert.assertEquals(files.length, 2);
        Assert.assertTrue(Arrays.asList(files).contains(file1));
        Assert.assertTrue(Arrays.asList(files).contains(file2));
    }

    /* Тестирование получения файла */
    @Test(dataProvider = "testFilesForStorage")
    public void testGetFile(File file) throws FileNameAlreadyExistsException {
        storage.write(file);
        Assert.assertEquals(storage.getFile(file.getFilename()), file);
    }

    /* Тестирование получения несуществующего файла */
    @Test
    public void testGetNonExistentFile() {
        Assert.assertNull(storage.getFile(NON_EXISTENT_FILE));
    }

    /* ДОПОЛНИТЕЛЬНЫЕ ТЕСТЫ */
    
    // Тест 1: Проверка обработки отрицательного размера хранилища
    @Test(dataProvider = "testNegativeSize")
    public void testFileStorageWithNegativeSize(int negativeSize) {
        try {
            storage = new FileStorage(negativeSize);
            Field field = FileStorage.class.getDeclaredField("maxSize");
            field.setAccessible(true);
            // Ожидаем, что отрицательный размер будет преобразован в 0 или положительное значение
            int actualSize = field.getInt(storage);
            Assert.assertTrue(actualSize >= 0, "Storage size should be non-negative");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            Assert.fail("Exception during reflection test", e);
        }
    }
    
    // Тест 2: Проверка удаления несуществующего файла
    @Test
    public void testDeleteNonExistentFile() {
        Assert.assertFalse(storage.delete(NON_EXISTENT_FILE));
    }
    
    // Тест 3: Проверка переполнения хранилища
    @Test
    public void testStorageOverflow() throws FileNameAlreadyExistsException {
        storage = new FileStorage(10); // Маленькое хранилище
        
        File largeFile = new File("large.txt", "This content is too long for the storage");
        File smallFile = new File("small.txt", "Small");
        
        // Попытка записи большого файла должна вернуть false
        Assert.assertFalse(storage.write(largeFile));
        
        // Запись маленького файла должна пройти успешно
        Assert.assertTrue(storage.write(smallFile));
    }
}