package com.movies.movieSuggestions.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConvertingDetail {
    public String convertingGenre(String genre){
        if(genre.equals("Action")){
            return "28";
        }
        else if(genre.equals("Adventure")){
            return "12";
        }
        else if(genre.equals("Animation")){
            return "16";
        }
        else if(genre.equals("Comedy")){
            return "35";
        }
        else if(genre.equals("Crime")){
            return "80";
        }
        else if(genre.equals("Documentary")){
            return "99";
        }
        else if(genre.equals("Drama")){
            return "18";
        }
        else if(genre.equals("Family")){
            return "10751";
        }
        else if(genre.equals("Fantasy")){
            return "14";
        }
        else if(genre.equals("History")){
            return "36";
        }
        else if(genre.equals("Horror")){
            return "27";
        }
        else if(genre.equals("Music")){
            return "10402";
        }
        else if(genre.equals("Mystery")){
            return "9648";
        }
        else if(genre.equals("Romance")){
            return "10749";
        }
        else if(genre.equals("Science Fiction")){
            return "10749";
        }
        else if(genre.equals("Thriller")){
            return "53";
        }
        else if(genre.equals("War")){
            return "10752";
        }
        else{
            return "10770";
        }
    }
    public String convertingLanguage(String language){
        if(language.equals("English")){
            return "en";
        }
        else if(language.equals("Telugu")){
            return "te";
        }
        else if(language.equals("Hindi")){
            return "hi";
        }
        else if(language.equals("Tamil")){
            return "ta";
        }
        else if(language.equals("Malayalam")){
            return "ml";
        }
        else if(language.equals("Kannada")){
            return "kn";
        }
        else if(language.equals("Korean")){
            return "ko";
        }
        else if(language.equals("Japanese")){
            return "ja";
        }
        else if(language.equals("Chinese")){
            return "zh";
        }
        else{
            return "it";
        }

    }
}
