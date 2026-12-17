package academy.fiveletters.game.result;

/**
 * Подсказка: позиция буквы ответа и сама буква.
 *
 * @param position позиция буквы, начиная с нуля
 * @param letter буква ответа
 */
public record Hint(int position, char letter) {}
