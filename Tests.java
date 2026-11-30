public class Tests {
    @Test
    public void testAddition(){
        Assertions.assertEquals(1+1,2);
    }

    @Test
    public void testInvalidAddition(){
        Assertions.assertEquals(1+2,2);
    }

    @Test
    public void testNotEquals(){
        Assertions.assertNotEquals(1+2,2);
    }

    @Test
    public void testException(){
        throw new IllegalArgumentException("Boo");
    }
}

