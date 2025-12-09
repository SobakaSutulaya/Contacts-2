package com.example.contacts2.controller;

import com.example.contacts2.entity.Contact;
import com.example.contacts2.repository.ContactRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactController {

    private final ContactRepository contactRepository;

    public ContactController(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    // ====== Просмотр списка — USER или ADMIN ======
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping({"/", "/contacts"})
    public String list(Model model,
                       @ModelAttribute("message") String message) {

        model.addAttribute("contacts", contactRepository.findAll());
        model.addAttribute("contact", new Contact());
        model.addAttribute("message", message);
        return "index";
    }

    // ====== Создание — только ADMIN ======
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/contacts")
    public String create(@Valid @ModelAttribute("contact") Contact contact,
                         BindingResult bindingResult,
                         RedirectAttributes ra,
                         Model model) {

        normalizeEmail(contact);

        if (checkEmailUnique(contact.getEmail(), null, bindingResult)) {
            model.addAttribute("contacts", contactRepository.findAll());
            return "index";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("contacts", contactRepository.findAll());
            return "index";
        }

        contactRepository.save(contact);
        ra.addFlashAttribute("message", "Контакт добавлен");
        return "redirect:/contacts";
    }

    // ====== Страница редактирования — только ADMIN ======
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/contacts/edit/{id}")
    public String edit(@PathVariable("id") Long id,
                       Model model,
                       RedirectAttributes ra) {

        return contactRepository.findById(id)
                .map(found -> {
                    model.addAttribute("contact", found);
                    return "edit";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("message", "Контакт не найден: " + id);
                    return "redirect:/contacts";
                });
    }

    // ====== Обновление — только ADMIN ======
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/contacts/update/{id}")
    public String update(@PathVariable("id") Long id,
                         @Valid @ModelAttribute("contact") Contact form,
                         BindingResult bindingResult,
                         RedirectAttributes ra,
                         Model model) {

        if (!contactRepository.existsById(id)) {
            ra.addFlashAttribute("message", "Контакт не найден: " + id);
            return "redirect:/contacts";
        }

        normalizeEmail(form);

        if (checkEmailUnique(form.getEmail(), id, bindingResult)) {
            model.addAttribute("contact", form);
            return "edit";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("contact", form);
            return "edit";
        }

        // гарантируем, что обновляем именно эту запись
        form.setId(id);
        contactRepository.save(form);

        ra.addFlashAttribute("message", "Контакт обновлён");
        return "redirect:/contacts";
    }

    // ====== Удаление — только ADMIN ======
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/contacts/delete/{id}")
    public String delete(@PathVariable("id") Long id,
                         RedirectAttributes ra) {

        if (contactRepository.existsById(id)) {
            contactRepository.deleteById(id);
            ra.addFlashAttribute("message", "Контакт удалён");
        } else {
            ra.addFlashAttribute("message", "Контакт не найден: " + id);
        }
        return "redirect:/contacts";
    }

    // ============ ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ============

    /** Приводим e-mail к единому виду. */
    private void normalizeEmail(Contact c) {
        if (c.getEmail() != null) {
            c.setEmail(c.getEmail().trim().toLowerCase());
        }
    }

    /**
     * Проверка уникальности e-mail.
     * @param email    нормализованный e-mail (может быть null)
     * @param ignoreId id записи, которую редактируем (null — при создании)
     * @return true, если добавлена ошибка "email уже используется"
     */
    private boolean checkEmailUnique(String email,
                                     Long ignoreId,
                                     BindingResult bindingResult) {

        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        boolean exists = (ignoreId == null)
                ? contactRepository.existsByEmail(email)
                : contactRepository.existsByEmailAndIdNot(email, ignoreId);

        if (exists) {
            bindingResult.rejectValue("email", "exists",
                    "Email уже используется");
            return true;
        }
        return false;
    }
}
