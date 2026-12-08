package utils;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class MyFileHandler
{
    public void writeToBinaryFile(String fileName, Object obj)
            throws FileNotFoundException, IOException
    {
        ObjectOutputStream writeToFile = null;
        try
        {
            writeToFile = new ObjectOutputStream(new FileOutputStream(fileName));
            writeToFile.writeObject(obj);
        }
        finally
        {
            if (writeToFile != null)
            {
                writeToFile.close();
            }
        }
    }

    public Object readFromBinaryFile(String fileName)
            throws FileNotFoundException, IOException, ClassNotFoundException
    {
        Object obj = null;
        ObjectInputStream readFromFile = null;
        try
        {
            readFromFile = new ObjectInputStream(new FileInputStream(fileName));
            obj = readFromFile.readObject();
        }
        finally
        {
            if (readFromFile != null)
            {
                readFromFile.close();
            }
        }
        return obj;
    }
}
