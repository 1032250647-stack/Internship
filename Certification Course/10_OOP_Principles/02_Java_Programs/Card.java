import java.util.Scanner;
import java.util.ArrayList;

public class Card {

    String face;
    String suit;

    public Card(String face, String suit) {
        this.face = face;
        this.suit = suit;
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String[] faces = {
                "2", "3", "4", "5", "6", "7", "8",
                "9", "10", "J", "Q", "K", "A"
        };

        String[] suits = { "♣", "♦", "♥", "♠" };

        ArrayList<Card> cards = new ArrayList<>();

        while (sc.hasNext()) {

            String input = sc.next();

            String face = input.substring(0, input.length() - 1);
            String suit = input.substring(input.length() - 1);

            cards.add(new Card(face, suit));
        }

        for (int i = 0; i < cards.size(); i++) {

            for (int j = i + 1; j < cards.size(); j++) {

                int face1 = java.util.Arrays.asList(faces)
                        .indexOf(cards.get(i).face);

                int face2 = java.util.Arrays.asList(faces)
                        .indexOf(cards.get(j).face);

                int suit1 = java.util.Arrays.asList(suits)
                        .indexOf(cards.get(i).suit);

                int suit2 = java.util.Arrays.asList(suits)
                        .indexOf(cards.get(j).suit);

                if (face1 > face2 ||
                        (face1 == face2 && suit1 > suit2)) {

                    Card temp = cards.get(i);
                    cards.set(i, cards.get(j));
                    cards.set(j, temp);
                }
            }
        }

        for (int i = 0; i < cards.size(); i++) {

            if (i > 0) {
                System.out.print(" ");
            }

            System.out.print(cards.get(i).face + cards.get(i).suit);
        }

        sc.close();
    }
}
