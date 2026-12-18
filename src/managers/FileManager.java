package managers;

import java.io.*;

public class FileManager {

    public static void saveData(Object data, String fileName) {

        File file = new File(fileName);

        File parent = file.getParentFile();

        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (ObjectOutputStream output =
                     new ObjectOutputStream(new FileOutputStream(file))) {

            output.writeObject(data);
            System.out.println(fileName + " saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    public static Object loadData(String fileName) {
        File file = new File(fileName);

        if (!file.exists()) {
            return null;
        }

        try (ObjectInputStream input =
                     new ObjectInputStream(new FileInputStream(fileName))) {

            return input.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading data: " + e.getMessage());
            return null;
        }
    }
}