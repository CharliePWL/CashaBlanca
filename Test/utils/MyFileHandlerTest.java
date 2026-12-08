package utils;

import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

public class MyFileHandlerTest
{
    @Test
    public void writeAndReadGivesSameObject() throws Exception
    {
        MyFileHandler fileHandler = new MyFileHandler();
        fileHandler.writeToBinaryFile("test.bin", "Hello");
        assertEquals("Hello", fileHandler.readFromBinaryFile("test.bin"));
        new File("test.bin").delete();
    }
}
