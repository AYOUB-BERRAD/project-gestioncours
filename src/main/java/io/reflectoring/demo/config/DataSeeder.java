package io.reflectoring.demo.config;

import io.reflectoring.demo.entities.Commentaire;
import io.reflectoring.demo.entities.Cours;
import io.reflectoring.demo.entities.Projet;
import io.reflectoring.demo.entities.SoumissionEtudiant;
import io.reflectoring.demo.entities.Utilisateur;
import io.reflectoring.demo.entities.Utilisateur.Role;
import io.reflectoring.demo.services.CommentaireService;
import io.reflectoring.demo.services.CoursService;
import io.reflectoring.demo.services.ProjetService;
import io.reflectoring.demo.services.SoumissionService;
import io.reflectoring.demo.services.UtilisateurService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UtilisateurService utilisateurService;
    
    @Autowired
    private CoursService coursService;
    
    @Autowired
    private ProjetService projetService;
    
    @Autowired
    private SoumissionService soumissionService;
    
    @Autowired
    private CommentaireService commentaireService;

    @Override
    public void run(String... args) throws Exception {
        // Prevent duplicate seeding
        if (utilisateurService.getUtilisateurByEmail("alice@test.com").isPresent()) {
            System.out.println("DataSeeder: Data already exists. Skipping population.");
            return;
        }

        System.out.println("DataSeeder: Starting database population...");

        // --- 1. Create Users ---
        // Instructors
        Utilisateur alice = new Utilisateur("Smith", "Alice", "alice@test.com", "password123", Role.INSTRUCTEUR);
        alice = utilisateurService.createUtilisateur(alice);
        
        Utilisateur charlie = new Utilisateur("Brown", "Charlie", "charlie@test.com", "password123", Role.INSTRUCTEUR);
        charlie = utilisateurService.createUtilisateur(charlie);

        // Students
        Utilisateur bob = new Utilisateur("Doe", "Bob", "bob@test.com", "password123", Role.ETUDIANT);
        bob = utilisateurService.createUtilisateur(bob);
        
        Utilisateur david = new Utilisateur("Bowie", "David", "david@test.com", "password123", Role.ETUDIANT);
        david = utilisateurService.createUtilisateur(david);
        
        System.out.println("DataSeeder: Users created.");

        // --- 2. Create Course ---
        // Alice creates a course
        Cours javaBasics = new Cours();
        javaBasics.setTitre("Java Basics");
        javaBasics.setDescription("Introduction to Java Programming");
        javaBasics.setCode("JAVA101");
        
        javaBasics = coursService.createCours(javaBasics, alice.getId());
        System.out.println("DataSeeder: Course 'Java Basics' created.");

        // --- 3. Create Project ---
        // Alice creates a project for the course
        Projet helloWorld = new Projet();
        helloWorld.setTitre("Hello World Project");
        helloWorld.setDescription("Write a Hello World app");
        helloWorld.setDateLimite(LocalDateTime.now().plusDays(7));
        
        helloWorld = projetService.createProjet(helloWorld, javaBasics.getId(), alice.getId());
        System.out.println("DataSeeder: Project 'Hello World' created.");
        
        // --- 4. Submit Project ---
        // Bob submits the project
        SoumissionEtudiant submission = new SoumissionEtudiant();
        submission.setFichierUrl("http://github.com/bob/homework");
        
        submission = soumissionService.createSoumission(submission, bob.getId(), helloWorld.getId());
        System.out.println("DataSeeder: Bob submitted project.");
        
        // --- 5. Grading and Comments ---
        // Alice grades the submission
        soumissionService.noterSoumission(submission.getId(), 18.5, "Excellent work!");
        System.out.println("DataSeeder: Submission graded.");
        
        // Alice comments on the submission
        Commentaire commentOnSub = new Commentaire();
        commentOnSub.setTexte("Bien joue.");
        commentaireService.createCommentaireSurSoumission(commentOnSub, alice.getId(), submission.getId());
        
        // Bob comments on the course
        Commentaire commentOnCourse = new Commentaire();
        commentOnCourse.setTexte("Super cours !");
        commentaireService.createCommentaireSurCours(commentOnCourse, bob.getId(), javaBasics.getId());
        
        System.out.println("DataSeeder: Comments added.");
        System.out.println("DataSeeder: Population complete!");
    }
}
