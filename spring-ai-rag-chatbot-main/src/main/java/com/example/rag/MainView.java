package com.example.rag;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.Unit;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.SucceededEvent;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.Scroller;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.InputStreamResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;

import java.util.List;

@Route("")
@PageTitle("Assistant RAG Premium")
public class MainView extends VerticalLayout {

    private final transient VectorStore vectorStore;
    private final transient JdbcTemplate jdbcTemplate;
    private final transient ChatService chatService;

    private final MultiSelectComboBox<String> uploadedFiles;
    private final VerticalLayout chatContainer;

    public MainView(VectorStore vectorStore, JdbcTemplate jdbcTemplate, ChatService chatService) {
        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
        this.chatService = chatService;

        setSizeFull();

        // Conteneur de Chat
        chatContainer = createChatContainer();
        Scroller scroller = new Scroller(chatContainer);
        scroller.setWidthFull();

        VerticalLayout chatBox = new VerticalLayout();
        chatBox.setMaxHeight(80, Unit.PERCENTAGE);
        chatBox.add(scroller);
        chatBox.setFlexGrow(1, scroller);

        // Barre de Message
        TextField messageField = createMessageField();
        Button askButton = createSendButton(chatService, messageField);
        Button clearHistory = createClearHistoryButton();

        HorizontalLayout messageBar = new HorizontalLayout(messageField, askButton, clearHistory);
        messageBar.setDefaultVerticalComponentAlignment(Alignment.BASELINE);
        messageBar.setWidthFull();
        messageBar.setFlexGrow(1, messageField);

        chatBox.add(messageBar);

        // Section de Téléchargement
        uploadedFiles = new MultiSelectComboBox<>("Fichiers à inclure");
        uploadedFiles.setWidthFull();
        uploadedFiles.getStyle().set("color", "#ffffff");
        uploadedFiles.getElement().executeJs(
                "const label = this.shadowRoot.querySelector('[part=\"label\"]');" +
                        "if(label) label.style.color = 'rgba(255, 255, 255, 0.8)';" +
                        "const inputField = this.shadowRoot.querySelector('[part=\"input-field\"]');" +
                        "if(inputField) inputField.style.backgroundColor = 'rgba(255, 255, 255, 0.05)';");
        refreshUploadedFiles();

        Upload upload = createUploadComponent();
        HorizontalLayout filesLayout = new HorizontalLayout(upload, uploadedFiles);
        filesLayout.setWidthFull();
        filesLayout.setDefaultVerticalComponentAlignment(Alignment.BASELINE);
        filesLayout.setFlexGrow(1, uploadedFiles);

        // Style global de la page (Dark Theme)
        getStyle().set("background", "radial-gradient(circle at top left, #1e293b, #0f172a)");
        getStyle().set("color", "#f8fafc");
        getStyle().set("font-family", "'Inter', sans-serif");

        add(filesLayout, new Hr(), chatBox);
        setFlexGrow(1, chatBox);
    }

    private VerticalLayout createChatContainer() {
        VerticalLayout layout = new VerticalLayout();
        layout.addClassName("chat-container");
        layout.setWidthFull();
        layout.setPadding(true);
        layout.setSpacing(true);
        // Effet Glassmorphism pour le conteneur
        layout.getStyle().set("background", "rgba(255, 255, 255, 0.03)");
        layout.getStyle().set("backdrop-filter", "blur(8px)");
        layout.getStyle().set("border", "1px solid rgba(255, 255, 255, 0.05)");
        layout.getStyle().set("border-radius", "24px");
        layout.getStyle().set("box-shadow", "0 4px 15px rgba(0, 0, 0, 0.2)");
        return layout;
    }

    private TextField createMessageField() {
        TextField questionField = new TextField("Posez votre question");
        questionField.setWidthFull();
        // Style de saisie pour Dark Mode avec support Shadow DOM (v2)
        questionField.getElement().executeJs(
                "const field = this;" +
                        "const input = field.shadowRoot ? field.shadowRoot.querySelector('input') : field.querySelector('input');"
                        +
                        "if(input) { input.style.color = '#ffffff'; input.style.caretColor = '#6366f1'; }" +
                        "const label = field.shadowRoot ? field.shadowRoot.querySelector('[part=\"label\"]') : null;" +
                        "if(label) label.style.color = 'rgba(255, 255, 255, 0.9)';" +
                        "const inputField = field.shadowRoot ? field.shadowRoot.querySelector('[part=\"input-field\"]') : null;"
                        +
                        "if(inputField) { " +
                        "  inputField.style.backgroundColor = 'rgba(255, 255, 255, 0.15)';" +
                        "  inputField.style.borderRadius = '14px';" +
                        "}");
        return questionField;
    }

    private Button createSendButton(ChatService chatService, TextField messageField) {
        Button askButton = new Button(VaadinIcon.PAPERPLANE.create(), event -> {
            String question = messageField.getValue();
            if (StringUtils.hasText(question)) {

                chatContainer.add(createMessageBlock(question, true));

                String response = chatService.ask(
                        question,
                        UI.getCurrent().getSession().getSession().getId(),
                        uploadedFiles.getValue()).getResult().getOutput().getContent(); // Mise à jour pour obtenir le
                                                                                        // contenu sous forme de chaîne

                chatContainer.add(createMessageBlock(response, false));
                messageField.clear();
            } else {
                Notification.show("Veuillez saisir une question");
            }
        });
        askButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        askButton.addClickShortcut(Key.ENTER);
        return askButton;
    }

    private Button createClearHistoryButton() {
        Button clearHistory = new Button(VaadinIcon.TRASH.create(), event -> {
            // Dans cette configuration simple, la mémoire du chat en mémoire est par bean,
            // donc vérifier le nettoyage peut être délicat sans exposer de méthode.
            // Mais la demande ne concernait que le bouton.
            // Idéalement, nous devrions appeler une méthode sur ChatService pour vider la
            // mémoire de cette session.
            // Pour l'instant, nous vidons simplement l'interface utilisateur.
            chatContainer.removeAll();
            Notification.show("Historique de chat effacé (Interface uniquement)");
        });
        clearHistory.addThemeVariants(ButtonVariant.LUMO_ERROR);
        return clearHistory;
    }

    private Upload createUploadComponent() {
        MultiFileMemoryBuffer buffer = new MultiFileMemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".txt", ".md", ".pdf");
        upload.addSucceededListener(event -> {
            String fileName = event.getFileName();
            try {
                TikaDocumentReader tikaReader = new TikaDocumentReader(
                        new InputStreamResource(buffer.getInputStream(fileName)));
                TextSplitter textSplitter = new TokenTextSplitter();
                List<Document> parsedDocuments = textSplitter.apply(tikaReader.get());
                parsedDocuments.forEach(document -> document.getMetadata().put("source", fileName));
                vectorStore.accept(parsedDocuments);

                refreshUploadedFiles();
                Notification.show("Fichier chargé : " + fileName);
                uploadedFiles.select(fileName);
            } catch (Exception e) {
                Notification.show("Erreur lors du traitement du fichier : " + e.getMessage());
                e.printStackTrace();
            }
        });
        upload.setWidthFull();
        return upload;
    }

    private void refreshUploadedFiles() {
        try {
            // Il peut être nécessaire d'ajuster la requête si le nom de la table diffère,
            // bien que le défaut soit 'vector_store'
            List<String> savedResources = jdbcTemplate.queryForList(
                    "SELECT distinct metadata->>'source' FROM vector_store", String.class);
            uploadedFiles.setItems(savedResources);
        } catch (Exception e) {
            // La table peut ne pas encore exister si aucun document n'a été indexé
        }
    }

    private Component createMessageBlock(String message, boolean isUser) {
        Div div = new Div(new Text(message));

        // Style Glassmorphism pour les bulles
        if (isUser) {
            div.getStyle().set("background", "linear-gradient(135deg, #4f46e5 0%, #3730a3 100%)");
            div.getStyle().set("color", "#ffffff");
            div.getStyle().set("border-radius", "20px 20px 4px 20px");
        } else {
            div.getStyle().set("background", "rgba(255, 255, 255, 0.08)");
            div.getStyle().set("color", "#e2e8f0");
            div.getStyle().set("backdrop-filter", "blur(10px)");
            div.getStyle().set("border", "1px solid rgba(255, 255, 255, 0.1)");
            div.getStyle().set("border-radius", "20px 20px 20px 4px");
        }

        div.getStyle().set("padding", "14px 20px");
        div.getStyle().set("margin-bottom", "16px");
        div.getStyle().set("box-shadow", "0 8px 32px 0 rgba(0, 0, 0, 0.2)");
        div.getStyle().set("max-width", "80%");
        div.getStyle().set("font-size", "1rem");
        div.getStyle().set("line-height", "1.6");
        div.getStyle().set("transition", "all 0.3s ease");

        if (isUser) {
            div.getStyle().set("align-self", "flex-end");
            div.getStyle().set("margin-left", "auto");
        } else {
            div.getStyle().set("align-self", "flex-start");
            div.getStyle().set("margin-right", "auto");
        }
        return div;
    }
}
