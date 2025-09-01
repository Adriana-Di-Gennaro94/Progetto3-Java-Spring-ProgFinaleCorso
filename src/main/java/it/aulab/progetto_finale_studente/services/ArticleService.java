package it.aulab.progetto_finale_studente.services;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import java.util.concurrent.CompletableFuture;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import it.aulab.progetto_finale_studente.dtos.ArticleDto;
import it.aulab.progetto_finale_studente.models.Article;
import it.aulab.progetto_finale_studente.models.User;
import it.aulab.progetto_finale_studente.models.Category;
import it.aulab.progetto_finale_studente.repositories.ArticleRepository;
import it.aulab.progetto_finale_studente.repositories.UserRepository;
// import jakarta.persistence.EntityNotFoundException;

@Service
public class ArticleService implements CrudService<ArticleDto, Article, Long> {
      
      @Autowired
      private UserRepository userRepository;
      
      @Autowired
      private ModelMapper modelMapper;
      
      @Autowired
      private ArticleRepository articleRepository;
      
      @Autowired
      private ImageService imageService;
      
      @Override
      public List<ArticleDto> readAll() {
            List<ArticleDto> dtos = new ArrayList<ArticleDto>();
            for (Article article : articleRepository.findAll()) {
                  dtos.add(modelMapper.map(article, ArticleDto.class));
            }
            return dtos;
      }
      
      @Override
      public ArticleDto read(Long key) {
            Optional<Article> optArticle = articleRepository.findById(key);
            if (optArticle.isPresent()) {
                  return modelMapper.map(optArticle.get(), ArticleDto.class);
            } else {
                  throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Author id" + key + " not found");
            }
      }
      
      @Override
      public ArticleDto create(Article article, Principal principal, MultipartFile file) {
            String url = "";
            
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null) {
                  CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
                  User user = (userRepository.findById(userDetails.getId())).get();
                  article.setUser(user);
            }
            
            if (!file.isEmpty()) {
                  try {
                        CompletableFuture<String> futureUrl = imageService.saveImageOnCloud(file);
                        url = futureUrl.get();
                  } catch (Exception e) {
                        e.printStackTrace();
                  }
            }
            
            article.setIsAccepted(null);
            
            article.setIsPublished(false);
            
            
            ArticleDto dto = modelMapper.map(articleRepository.save(article), ArticleDto.class);
            if (!file.isEmpty()) {
                  imageService.saveImageOnDB(url, article);
            }
            
            return dto;
      }
      
      @Override
      public ArticleDto update(Long key, Article updatedArticle, MultipartFile file) {
            String url = "";
            
            // Controllo l'esistenza dell'articolo in base al suo id
            if (articleRepository.existsById(key)) {
                  // Assegno all'articolo proveniente dal form lo stesso id dell'articolo originale
                  updatedArticle.setId(key);
                  
                  // Recupero l'articolo originale non modificato
                  Article article = articleRepository.findById(key).get();
                  article.setTitle(updatedArticle.getTitle());
                  article.setCategory(updatedArticle.getCategory());
                  article.setSubtitle(updatedArticle.getSubtitle());
                  article.setBody(updatedArticle.getBody());
                  article.setPublishDate(updatedArticle.getPublishDate());
                  article.setIsPublished(updatedArticle.getIsPublished());
                  
                  
                  // Imposto l'utente del form con l'utente dell'articolo originale
                  updatedArticle.setUser(article.getUser());
                  
                  // Faccio un controllo sulla presenza o meno del file nell'articolo del form
                  // quindi capisco se devo modificare o meno l'immagine
                  if (!file.isEmpty()) {
                        try {
                              //Elimino l'immagine precedente oppure mantengo
                              // imageService.deleteImage(article.getImage().getPath());
                              if (article.getImage() != null && article.getImage().getPath() != null) {
                                    imageService.deleteImage(article.getImage().getPath());
                              }
                              try {
                                    CompletableFuture<String> futureUrl = imageService.saveImageOnCloud(file);
                                    url = futureUrl.get();
                              } catch (Exception e) {
                                    e.printStackTrace();
                              }
                              // Salvo la nuova immagine nel db
                              imageService.saveImageOnDB(url, article);
                              //Si torna in revisione perche' l'immagine e' stata cambiata
                              article.setIsAccepted(null);
                              return modelMapper.map(articleRepository.save(article), ArticleDto.class);
                        } catch (Exception e) {
                              e.printStackTrace();
                        }
                  } else if (article.getImage() == null) {
                        // Se l'articolo originale non ha un'immagine e nemmeno quello da modificare,
                        // allora sicuramente non è stata fatta alcuna modifica
                        updatedArticle.setImage(null);
                        updatedArticle.setIsAccepted(article.getIsAccepted());
                        return modelMapper.map(articleRepository.save(updatedArticle), ArticleDto.class);
                        // updatedArticle.setImage(article.getImage());
                  } else {
                        // Se l'immagine non è stata modificata devo fare un check su tutti gli altri campi:
                        // se sono diversi, l'articolo torna in revisione
                        // Se l'immagine non è stata modificata posso impostare sull'articolo modificato
                        // la stessa immagine dell'articolo originale
                        updatedArticle.setImage(article.getImage());
                        
                        if (!updatedArticle.equals(article)) {
                              updatedArticle.setIsAccepted(null); // L'articolo torna in revisione
                        } else {
                              updatedArticle.setIsAccepted(article.getIsAccepted());
                        }
                        updatedArticle.setIsAccepted(null); // resetta lo stato di revisione
                        return modelMapper.map(articleRepository.save(updatedArticle), ArticleDto.class);
                  }   
            } else {
                  throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            } 
            return null;
      }
      
      @Override
      public void delete(Long key) {
            if (articleRepository.existsById(key)) {
                  Article article = articleRepository.findById(key).get();
                  try {
                        String path = article.getImage().getPath();
                        article.getImage().setArticle(null);
                        imageService.deleteImage(path);
                  } catch (Exception e) {
                        e.printStackTrace();
                  }
                  articleRepository.deleteById(key);
            } else {
                  throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
                  
            }
      }
      
      public List<ArticleDto> searchByCategory(Category category) {
            List<ArticleDto> dtos = new ArrayList<ArticleDto>();
            for (Article article : articleRepository.findByCategory(category)) {
                  dtos.add(modelMapper.map(article, ArticleDto.class));
            }
            return dtos;
      }
      
      public List<ArticleDto> searchByAuthor(User user) {
            List<ArticleDto> dtos = new ArrayList<ArticleDto>();
            for (Article article : articleRepository.findByUser(user)) {
                  dtos.add(modelMapper.map(article, ArticleDto.class));
            }
            return dtos;
      }
      
      public void setIsAccepted(Boolean result, Long id){
            Article article = articleRepository.findById(id).get();
            article.setIsAccepted(result);
            articleRepository.save(article);
      }
      
      // public int countUnpublishedArticles(User user) {
      //       return articleRepository.findByUserAndIsPublishedFalse(user);
      // }
      
      // public int countUnpublishedArticles(User user) {
      //       if (user == null) return 0;
      //       return articleRepository.findByUserAndIsPublishedFalse(user);
      // }
      
      public int countUnpublishedArticles(User user) {
            return articleRepository.countByUserAndIsPublishedFalse(user);
      }
      
      
      public List<ArticleDto> search(String keyword) {
            List<ArticleDto> dtos = new ArrayList<ArticleDto>();
            for (Article article : articleRepository.search(keyword)) {
                  dtos.add(modelMapper.map(article, ArticleDto.class));
            }
            return dtos;
      }
      
}
