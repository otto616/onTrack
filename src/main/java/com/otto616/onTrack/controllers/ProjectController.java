package com.otto616.onTrack.controllers;

import com.otto616.onTrack.models.*;
import com.otto616.onTrack.repositories.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ProjectController {

    private final ProjectAssignmentRepository projectAssignmentRepository;
    private final ProjectRepository projectRepository;
    private final ProviderRepository providerRepository;
    private final WorkerRepository workerRepository;
    private final MachineryRepository machineryRepository;

    public ProjectController(ProjectAssignmentRepository projectAssignmentRepository, ProjectRepository projectRepository, ProviderRepository providerRepository, WorkerRepository workerRepository, MachineryRepository machineryRepository) {
        this.projectAssignmentRepository = projectAssignmentRepository;
        this.projectRepository = projectRepository;
        this.providerRepository = providerRepository;
        this.workerRepository = workerRepository;
        this.machineryRepository = machineryRepository;
    }

    public static class ProjectSearchResult {
        public String name;
        public String detail;
        public String url;
    }

    @GetMapping("/api/projects/autocomplete")
    @ResponseBody
    public List<Map<String, String>> projectAutocomplete(@RequestParam("q") String q) {
        List<Map<String, String>> results = new ArrayList<>();
        if (q == null || q.length() < 2) return results;

        String query = q.toLowerCase();
        List<Project> matchingProjects = projectRepository.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(query))
                .toList();

        for (Project p : matchingProjects) {
            Map<String, String> dto = new HashMap<>();
            dto.put("name", p.getName());

            List<ProjectAssignment> assignments = projectAssignmentRepository.findAll().stream()
                    .filter(a -> a.getProject().getId().equals(p.getId()))
                    .toList();

            if (!assignments.isEmpty()) {
                LocalDate start = assignments.get(0).getStartDate();
                LocalDate end = assignments.get(0).getEndDate();
                dto.put("startDate", start != null ? start.toString() : "");
                dto.put("endDate", end != null ? end.toString() : "");
            } else {
                dto.put("startDate", "");
                dto.put("endDate", "");
            }
            results.add(dto);
        }
        return results;
    }

    @GetMapping("/projects")
    public String listProjects(@RequestParam(value = "search", required = false) String search, Model model) {
        List<ProjectAssignment> assignments = projectAssignmentRepository.findAllByOrderByStartDateDesc();

        if (search != null && !search.isBlank()) {
            String q = search.toLowerCase();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            assignments = assignments.stream().filter(a ->
                    a.getProject().getName().toLowerCase().contains(q) ||
                            a.getProvider().getName().toLowerCase().contains(q) ||
                            (a.getWorker() != null && a.getWorker().getName().toLowerCase().contains(q)) ||
                            (a.getMachinery() != null && a.getMachinery().getName().toLowerCase().contains(q)) ||
                            (a.getStartDate() != null && a.getStartDate().format(formatter).contains(q)) ||
                            (a.getEndDate() != null && a.getEndDate().format(formatter).contains(q))
            ).collect(Collectors.toList());
        }

        model.addAttribute("assignments", assignments);
        model.addAttribute("searchQuery", search);

        model.addAttribute("providers", providerRepository.findByIsActiveTrueOrderByNameAsc());
        model.addAttribute("workers", workerRepository.findAll().stream().filter(Worker::isActive).collect(Collectors.toList()));
        model.addAttribute("machineries", machineryRepository.findAll().stream().filter(Machinery::isActive).collect(Collectors.toList()));

        return "projects";
    }

    @Transactional
    @PostMapping("/projects/assignment/new")
    public String assignGlobalProject(@RequestParam("projectName") String projectName,
                                      @RequestParam("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                      @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
                                      @RequestParam("resourceType") String resourceType,
                                      @RequestParam("resourceId") Long resourceId) {

        Project project = projectRepository.findByNameIgnoreCase(projectName).orElseGet(() -> {
            Project p = new Project();
            p.setName(projectName);
            return projectRepository.save(p);
        });

        ProjectAssignment assignment = new ProjectAssignment();
        assignment.setProject(project);
        assignment.setStartDate(startDate);
        assignment.setEndDate(endDate);

        if ("WORKER".equals(resourceType)) {
            Worker w = workerRepository.findById(resourceId).orElseThrow();
            assignment.setWorker(w);
            assignment.setProvider(w.getProvider());
        } else if ("MACHINERY".equals(resourceType)) {
            Machinery m = machineryRepository.findById(resourceId).orElseThrow();
            assignment.setMachinery(m);
            assignment.setProvider(m.getProvider());
        } else if ("PROVIDER".equals(resourceType)) {
            Provider p = providerRepository.findById(resourceId).orElseThrow();
            assignment.setProvider(p);
        }

        projectAssignmentRepository.save(assignment);
        return "redirect:/projects";
    }

    @GetMapping("/projects/assignment/{id}/delete")
    public String deleteGlobalAssignment(@PathVariable Long id) {
        projectAssignmentRepository.deleteById(id);
        return "redirect:/projects";
    }

    @GetMapping("/projects/catalog")
    public String listProjectCatalog(Model model) {
        model.addAttribute("projects", projectRepository.findAll());
        return "project-catalog";
    }

    @GetMapping("/projects/catalog/new")
    public String newProjectForm(Model model) {
        model.addAttribute("project", new Project());
        return "project-form";
    }

    @PostMapping("/projects/catalog/new")
    public String saveProject(@ModelAttribute Project project) {
        projectRepository.save(project);
        return "redirect:/projects/catalog";
    }

    @GetMapping("/projects/catalog/{id}/edit")
    public String editProjectForm(@PathVariable Long id, Model model) {
        model.addAttribute("project", projectRepository.findById(id).orElseThrow());
        return "project-form";
    }

    @PostMapping("/projects/catalog/{id}/edit")
    public String updateProject(@PathVariable Long id, @ModelAttribute Project projectForm) {
        Project project = projectRepository.findById(id).orElseThrow();
        project.setName(projectForm.getName());
        projectRepository.save(project);
        return "redirect:/projects/catalog";
    }

    @Transactional
    @GetMapping("/projects/catalog/{id}/delete")
    public String deleteProject(@PathVariable Long id) {
        Project project = projectRepository.findById(id).orElseThrow();
        List<ProjectAssignment> assignments = projectAssignmentRepository.findAll().stream()
                .filter(a -> a.getProject().getId().equals(id)).toList();
        projectAssignmentRepository.deleteAll(assignments);
        projectRepository.delete(project);
        return "redirect:/projects/catalog";
    }
}