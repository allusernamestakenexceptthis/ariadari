package com.gomilkyway.profile.adari.utils;
import java.util.*;
import org.passay.*;
import org.passay.rule.*;
import org.passay.data.EnglishCharacterData;
import com.gomilkyway.profile.adari.annotations.ValidPassword;
import jakarta.validation.*;
public class ValidPasswordValidator implements ConstraintValidator<ValidPassword,String> {
    private List<Rule> rules;
    @Override public void initialize(ValidPassword a) {
        rules=new ArrayList<>();rules.add(new LengthRule(a.minLength(),a.maxLength()));
        if(a.hasUppercase()) rules.add(new CharacterRule(EnglishCharacterData.UpperCase,1));
        if(a.hasLowercase()) rules.add(new CharacterRule(EnglishCharacterData.LowerCase,1));
        if(a.hasDigit()) rules.add(new CharacterRule(EnglishCharacterData.Digit,1));
        if(a.hasSpecial()) rules.add(new CharacterRule(EnglishCharacterData.Special,1));
    }
    @Override public boolean isValid(String password,ConstraintValidatorContext context) {
        return password!=null && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=72 && new DefaultPasswordValidator(rules).validate(new PasswordData(password)).isValid();
    }
}
