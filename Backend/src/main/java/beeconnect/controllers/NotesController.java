package beeconnect.controllers;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import beeconnect.entities.Notes;
import beeconnect.service.NotesService;

@RestController
@RequestMapping("/notes")
public class NotesController {

    @Autowired
    private NotesService notesService;

    @GetMapping("/{rucheId}")
    public ResponseEntity<List<Notes>> getNotesByRucheId(@PathVariable Long rucheId) {
        List<Notes> notes = notesService.findByRucheId(rucheId);
        return new ResponseEntity<>(notes, HttpStatus.OK);
    }

    @PostMapping("/add/{rucheId}")
    public ResponseEntity<Notes> addNoteByRucheId(@PathVariable Long rucheId, @RequestBody Notes note) {
        Notes addedNote = notesService.addByRucheId(rucheId, note);
        return new ResponseEntity<>(addedNote, HttpStatus.CREATED);
    }

    @PutMapping("/update/{noteId}")
    public ResponseEntity<Notes> updateNote(@PathVariable Long noteId,@RequestBody Notes note) {
        Notes updatedNote = notesService.update(noteId,note);
        return new ResponseEntity<>(updatedNote, HttpStatus.OK);
    }

    @DeleteMapping("/delete/{noteId}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long noteId) {
        notesService.delete(noteId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

