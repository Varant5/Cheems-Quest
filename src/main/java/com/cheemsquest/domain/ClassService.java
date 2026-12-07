package com.cheemsquest.domain;

import com.cheemsquest.engine.hero.CharacterClass;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class ClassService {

    public List<ClassView> list() {
        return Arrays.stream(CharacterClass.values()).map(ClassView::of).toList();
    }
}
