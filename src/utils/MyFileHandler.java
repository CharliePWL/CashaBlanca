package utils;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class MyFileHandler
{
    public void writeToBinaryFile(String fileName, Object obj) throws IOException
    {
        ObjectOutputStream out = null;
        try
        {
            FileOutputStream fileOut = new FileOutputStream(fileName);
            out = new ObjectOutputStream(fileOut);
            out.writeObject(obj);
        }
        finally
        {
            if (out != null)
            {
                out.close();
            }
        }
    }

    public Object readFromBinaryFile(String fileName) throws IOException, ClassNotFoundException
    {
        ObjectInputStream in = null;
        try
        {
            FileInputStream fileIn = new FileInputStream(fileName);
            in = new ObjectInputStream(fileIn);
            return in.readObject();
        }
        finally
        {
            if (in != null)
            {
                in.close();
            }
        }
    }
}
