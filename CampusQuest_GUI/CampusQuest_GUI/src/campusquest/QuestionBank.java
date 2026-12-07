package campusquest;

import java.util.ArrayList;

// Holds the content of the game: all quests and all challenges.
public class QuestionBank {

    public static ArrayList<Quest> createQuests() {
        ArrayList<Quest> list = new ArrayList<Quest>();
        list.add(new Quest("Welcome to Campus",
                "Solve every challenge at the Main Gate.", "Main Gate", 20));
        list.add(new Quest("Library Explorer",
                "Solve every challenge in the Library.", "Library", 20));
        list.add(new Quest("Lab Researcher",
                "Solve every challenge in the Computer Lab.", "Computer Lab", 20));
        list.add(new Quest("Cafeteria Helper",
                "Solve every challenge in the Cafeteria.", "Cafeteria", 20));
        list.add(new Quest("Event Volunteer",
                "Solve every challenge in the Auditorium.", "Auditorium", 20));
        list.add(new Quest("Sports Star",
                "Solve every challenge at the Sports Ground.", "Sports Ground", 20));
        list.add(new Quest("Campus Champion",
                "Solve every challenge in the Administration Building. This is the final quest!",
                "Administration Building", 50));
        return list;
    }

    public static ArrayList<Challenge> createChallenges() {
        ArrayList<Challenge> list = new ArrayList<Challenge>();
        // ----- Main Gate -----
        list.add(new RiddleChallenge(1, "Main Gate",
                "I have a face and two hands, but no arms or legs. What am I?",
                "clock", 15, "It tells you the time."));
        String[] options2 = {"Monitor", "Printer", "Keyboard", "Speaker"};
        list.add(new QuizChallenge(2, "Main Gate",
                "Which of these is an input device?",
                options2, "C", 15, "You press its keys to type."));

        // ----- Library -----
        list.add(new RiddleChallenge(3, "Library",
                "I have pages and a spine, but I am not a person. What am I?",
                "book", 15, "You can find thousands of me here."));
        list.add(new PuzzleChallenge(4, "Library",
                "Word puzzle! Unscramble the letters to make a word: RYBRALI",
                "library", 15, "You are standing in one.", 45));

        // ----- Computer Lab -----
        String[] options5 = {"Central Program Utility", "Central Processing Unit",
                "Computer Personal Unit", "Core Process Update"};
        list.add(new QuizChallenge(5, "Computer Lab",
                "What does CPU stand for?",
                options5, "B", 15, "It is the main chip that processes data."));
        list.add(new PuzzleChallenge(6, "Computer Lab",
                "Number puzzle! What is the binary number 101 in decimal?",
                "5", 15, "Add 4 + 0 + 1.", 40));

        // ----- Cafeteria -----
        list.add(new RiddleChallenge(7, "Cafeteria",
                "What has to be broken before you can use it?",
                "egg", 15, "Many people eat it for breakfast."));
        list.add(new MemoryChallenge(8, "Cafeteria",
                "Memory challenge! Remember the number sequence.",
                "7 3 9 1", 15, "Think of it as 73 and 91.", 5));

        // ----- Auditorium -----
        String[] options9 = {"Venus", "Mars", "Jupiter", "Saturn"};
        list.add(new QuizChallenge(9, "Auditorium",
                "Which planet is known as the Red Planet?",
                options9, "B", 15, "It is named after the Roman god of war."));
        list.add(new PuzzleChallenge(10, "Auditorium",
                "Logic puzzle! If 3 cats catch 3 mice in 3 minutes, how many cats "
                + "are needed to catch 100 mice in 100 minutes?",
                "3", 20, "Each cat catches one mouse every 3 minutes.", 60));

        // ----- Sports Ground -----
        list.add(new RiddleChallenge(11, "Sports Ground",
                "I am round and you can kick or throw me in many games. What am I?",
                "ball", 15, "Football and cricket both use me."));
        list.add(new MemoryChallenge(12, "Sports Ground",
                "Memory challenge! Remember the number sequence.",
                "4 8 2 6 5", 15, "Most of the numbers are even.", 6));

        // ----- Administration Building (final location) -----
        list.add(new PuzzleChallenge(13, "Administration Building",
                "Number puzzle! What comes next? 2, 4, 8, 16, __",
                "32", 20, "Each number is double the one before.", 30));
        list.add(new MemoryChallenge(14, "Administration Building",
                "Memory challenge! Remember the number sequence.",
                "9 2 7 4 1 6", 20, "Think of it as 927 and 416.", 7));
        return list;
    }
}
