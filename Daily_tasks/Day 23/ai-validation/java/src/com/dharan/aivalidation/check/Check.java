package com.dharan.aivalidation.check;

import java.util.function.Supplier;

public record Check(String requirement, String expected, Supplier<String> draft, Supplier<String> corrected) {
}
