package com.fasterxml.jackson.databind.deser.dos;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.Date;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

public class DeepArrayWrappingForDeser3590Test extends BaseMapTest
{
    // 05-Sep-2022, tatu: Before fix, failed with 5000
    private final static int TOO_DEEP_NESTING = 12;

    // Nesting level used by the actual attack: before fix, unwrapping this
    // deep a nesting of wrapper Arrays failed with StackOverflowError
    private final static int EXPLOIT_NESTING = 9999;

    private final ObjectMapper MAPPER = newObjectMapper()
            .enable(DeserializationFeature.UNWRAP_SINGLE_VALUE_ARRAYS);

    private final static String TOO_DEEP_DOC = _nestedDoc(TOO_DEEP_NESTING, "[ ", "] ", "123");

    private final static String EXPLOIT_DOC = _nestedDoc(EXPLOIT_NESTING, "[ ", "] ", "123");

    public void testArrayWrappingForBoolean() throws Exception
    {
        _testArrayWrappingFor(Boolean.class);
        _testArrayWrappingFor(Boolean.TYPE);
    }

    public void testArrayWrappingForByte() throws Exception
    {
        _testArrayWrappingFor(Byte.class);
        _testArrayWrappingFor(Byte.TYPE);
    }

    public void testArrayWrappingForShort() throws Exception
    {
        _testArrayWrappingFor(Short.class);
        _testArrayWrappingFor(Short.TYPE);
    }

    public void testArrayWrappingForInt() throws Exception
    {
        _testArrayWrappingFor(Integer.class);
        _testArrayWrappingFor(Integer.TYPE);
    }

    public void testArrayWrappingForLong() throws Exception
    {
        _testArrayWrappingFor(Long.class);
        _testArrayWrappingFor(Long.TYPE);
    }

    public void testArrayWrappingForFloat() throws Exception
    {
        _testArrayWrappingFor(Float.class);
        _testArrayWrappingFor(Float.TYPE);
    }

    public void testArrayWrappingForDouble() throws Exception
    {
        _testArrayWrappingFor(Double.class);
        _testArrayWrappingFor(Double.TYPE);
    }

    public void testArrayWrappingForDate() throws Exception
    {
        _testArrayWrappingFor(Date.class);
    }

    public void testArrayWrappingForPoint() throws Exception
    {
        try {
            MAPPER.readValue("[[[[[[{\"x\":[[[[[[[5]]]]]]],\"y\":[[[[[[[[[[[[[3]]]]]]]]]]]]]}]]]]]]", Point.class);
            fail("Should not pass");
        } catch (MismatchedInputException e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Arrays not allowed");
        }
    }

    public void testArrayWrappingForPointPass() throws Exception
    {
        try {
            MAPPER.readValue("[[[[[[{\"x\":[[[[[[[5]]]]]]],\"y\":[[[[[[[[[3]]]]]]]]]}]]]]]]", Point.class);
        } catch (MismatchedInputException e) {
            fail("Should not throw exception");
        }
    }

    // Deeply nested wrapper Arrays for root-level primitive/scalar values,
    // at the nesting level of the actual attack
    public void testDeepArrayWrappingForScalars() throws Exception
    {
        final Class<?>[] types = new Class<?>[] {
                Boolean.class, Boolean.TYPE, Byte.class, Byte.TYPE,
                Short.class, Short.TYPE, Integer.class, Integer.TYPE,
                Long.class, Long.TYPE, Float.class, Float.TYPE,
                Double.class, Double.TYPE, Character.class, Character.TYPE,
                BigInteger.class, BigDecimal.class, String.class,
                Date.class, Calendar.class
        };
        for (Class<?> cls : types) {
            _testArrayWrappingFor(EXPLOIT_DOC, cls);
        }
    }

    // Deeply nested wrapper Arrays for elements of primitive arrays
    public void testDeepArrayWrappingForPrimitiveArrayElements() throws Exception
    {
        final String doc = "[ " + EXPLOIT_DOC + " ]";
        final Class<?>[] types = new Class<?>[] {
                boolean[].class, byte[].class, short[].class, int[].class,
                long[].class, float[].class, double[].class
        };
        for (Class<?> cls : types) {
            _testArrayWrappingFor(doc, cls);
        }
    }

    // Deeply nested wrapper Arrays for primitive properties of POJOs
    public void testDeepArrayWrappingForPojoProperty() throws Exception
    {
        _testArrayWrappingFor("{\"x\":" + EXPLOIT_DOC + "}", Point.class);
    }

    private void _testArrayWrappingFor(Class<?> cls) throws Exception
    {
        _testArrayWrappingFor(TOO_DEEP_DOC, cls);
    }

    private void _testArrayWrappingFor(String doc, Class<?> cls) throws Exception
    {
        try {
            MAPPER.readValue(doc, cls);
            fail("Should not pass for "+cls.getName());
        } catch (MismatchedInputException e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Arrays not allowed");
        }
    }

    private static String _nestedDoc(int nesting, String open, String close, String content) {
        StringBuilder sb = new StringBuilder(nesting * (open.length() + close.length()));
        for (int i = 0; i < nesting; ++i) {
            sb.append(open);
            if ((i & 31) == 0) {
                sb.append("\n");
            }
        }
        sb.append("\n").append(content).append("\n");
        for (int i = 0; i < nesting; ++i) {
            sb.append(close);
            if ((i & 31) == 0) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

}
