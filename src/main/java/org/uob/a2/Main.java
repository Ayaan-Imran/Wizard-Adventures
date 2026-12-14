package org.uob.a2;

import java.util.Scanner;
import org.uob.a2.loader.*;
import org.uob.a2.parser.*;
import org.uob.a2.gameobjects.*;

public class Main {
    public static void clearScreen() {
        System.out.print("\u001B[2J\u001B[H");
        System.out.flush();
    }
    
    public static void main(String[] args) {   
        final String RED = "\u001B[31m";
        final String RESET = "\u001B[0m";
        final String BOLD = "\033[1m[";

        String[] adminScreenDisplayArray = {
            "+---------------------------------------------------------------------------------------------------+",
            "|                                                                                                   |",
            "|                                                                                                   |",
            "|                                             .------.                                              |",
            "|                                            / .----. #                                             |".replace("#", "\\"),
            "|                                           | /      # |                                            |".replace("#", "\\"),
            "|                                           | |      | |                                            |",
            "|                                          [============]                                           |",
            "|                                          [  .------.  ]                                           |",
            "|                                          [  |  ()  |  ]                                           |",
            "|                                          [  |  ()  |  ]                                           |",
            "|                                          [  |  ||  |  ]                                           |",
            "|                                          [============]                                           |",
            "|                                                                                                   |",
            "|                                             \033[1m[ADMIN]\u001B[0m                                               |",
            "|                                                                                                   |",
            "|                                                                                                   |",
            "|                                                                                                   |",
            "|                                                                                                   |",
            "+---------------------------------------------------------------------------------------------------+"
        };
        
        final WinEndCondition w = new WinEndCondition("mana", 40);
        final LooseEndCondition l = new LooseEndCondition("mana", 5);
        Scanner scanner = new Scanner(System.in);
        
        GameMap map = null;
        try {
            MapLoader loader = new MapLoader(
                "map/layout.txt",
                "map/content.txt",
                "map/ascii.txt"
            );
            map = loader.load();
            map.addEndCondition(w);
            map.addEndCondition(l);
            
        } catch (Exception e) {
            System.out.println(RED + "[DENIED] An error occurred" + RESET);
            System.out.println(e);
            return;
        }

        Parser parser = new Parser();

        boolean passwordFail = false;
        if (args != null && args.length > 0 && "admin".equals(args[0])) {
            clearScreen();

            for (String row : adminScreenDisplayArray) {
                System.out.println(row);
            }

            System.out.println();
            System.out.print("\u001B[92m\u001B[1mroot@sys:~$ \u001B[0m\u001B[92mENTER PASSWORD\u001B[5m>>\u001B[0m ");
            String password = scanner.nextLine();
            
            passwordFail = !parser.verifyPwd(password);
        }

        clearScreen();

        if (passwordFail) {
            System.out.println(RED + BOLD + "[DENIED] " + RESET + RED + "Wrong password entered" + RESET);
            
        } else {
            String previousOutput = "";
            
            while (map.isRunning()) {
                for (String row : map.getCurrentRoom().getDisplayArray()) {
                    System.out.println(row);
                }

                if (!previousOutput.trim().isEmpty()) System.out.println();
                System.out.println(previousOutput);
                if (!previousOutput.trim().isEmpty()) System.out.println();
                
                System.out.print("> ");
                String input = scanner.nextLine();

                previousOutput = parser.parse(map, input);
                clearScreen();
            }

            System.out.println(previousOutput);
        }
    }
}

// Milestone 2