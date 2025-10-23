import java.io.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


public class BuildIndex {
    public static void main(String[] args){
        String filePathString = args[0];

        Indexer idx = new Indexer(filePathString);
        idx.main();

        String prefix = "corpus";
        int startIndex = filePathString.lastIndexOf(prefix);
        int endIndex = filePathString.lastIndexOf(".txt");
        String fileName = filePathString.substring(startIndex, endIndex).concat(".ser");

        // try {
        //     FileOutputStream fos = new FileOutputStream(fileName);
        //     ObjectOutputStream oos = new ObjectOutputStream(fos);
        //     oos.writeObject(idx);
            
        //     oos.close();
        //     fos.close();
        // } catch (IOException e) {
        //     e.printStackTrace();	
        // } 

        try (
            FileOutputStream fos = new FileOutputStream(fileName);
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            ObjectOutputStream oos = new ObjectOutputStream(bos)
        ) {
            oos.writeObject(idx);
        } catch (IOException e) {
            e.printStackTrace();    
        } 
    }
}

