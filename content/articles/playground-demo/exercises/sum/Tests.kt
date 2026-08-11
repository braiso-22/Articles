import org.junit.Assert
import org.junit.Test

class SumTest {
    @Test
    fun sumsPositives() {
        Assert.assertEquals(5, sum(2, 3))
    }

    @Test
    fun sumsNegatives() {
        Assert.assertEquals(-5, sum(-2, -3))
    }
}
