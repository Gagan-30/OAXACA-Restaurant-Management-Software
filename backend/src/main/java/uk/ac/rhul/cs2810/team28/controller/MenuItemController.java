package uk.ac.rhul.cs2810.team28.controller;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.team28.model.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.MenuItemRepository;

/**
 * Rest controller for a Menu Item.
 */
@RestController
/*
 * Class for controlling Menu Items on database. Contains methods to add items to the menu, remove
 * items, update items and reorder menu list.
 */

public class MenuItemController {

    private MenuItemRepository menuItemRepository;

    /**
     * Constructor for class that controls the creation of grades.
     *
     * @param menuItemRepository A MenuItem object to have operations undergone on.
     */
    public MenuItemController(MenuItemRepository menuItemRepository) {
      this.menuItemRepository = menuItemRepository;
    }

    @PostMapping(value = "/grades/addGrade")
    public ResponseEntity<MenuItem> addItem(@RequestBody Map<String, String> params) {
      // `params` contains three parameters: `student_id`, `module_code`, and `score`
      // Find the student by using `student_id`
      // Find the module by using the `module_code`
      // Create a Grade object and set all values except for `id`
      // Save the Grade object.
      // Return the saved Grade object that contains automatically created `id`.

      Student student =
          studentRepository.findById(Long.valueOf(params.get("student_id"))).orElseThrow();
      Module module =
          moduleRepository.findById(params.get("module_code")).orElseThrow();

      Grade grade = new Grade();
      grade.setStudent(student);
      grade.setScore(Integer.valueOf(params.get("score")));
      grade.setModule(module);

      grade = gradeRepository.save(grade);
      return ResponseEntity.ok(grade);
}
