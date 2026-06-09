package kkbe.kkbe;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HelloWorldTest {

    @Test
    void assertEquals(){
        HelloWorld testClass = new HelloWorld();

        String toTestString = testClass.helloWorld();
        String testString = "hello world";

        Assertions.assertEquals(testString, toTestString);
    }
}
