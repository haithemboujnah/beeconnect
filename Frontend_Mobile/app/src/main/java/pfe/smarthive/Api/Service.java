package pfe.smarthive.Api;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import pfe.smarthive.Contactmsgs.MessageRequest;
import pfe.smarthive.Contactmsgs.MsgContact;
import pfe.smarthive.Notif.Notification;
import pfe.smarthive.model.Agriculteur;
import pfe.smarthive.model.AnnonceFav;
import pfe.smarthive.model.Apiculteur;
import pfe.smarthive.model.Capteur;
import pfe.smarthive.model.EmailAndPasswordRequest;
import pfe.smarthive.model.LoginResponse;
import pfe.smarthive.model.Notes;
import pfe.smarthive.model.ThingSpeakResponse;
import pfe.smarthive.model.User;
import pfe.smarthive.model.Ruche;
import pfe.smarthive.model.Annonce;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface Service {
    @POST("user/login")
    Call<LoginResponse> loginUser(@Body EmailAndPasswordRequest emailAndPasswordRequest);

    @POST("user/signupAPI")
    Call<User> signupApiculteur(@Body Map<String, Object> request);

    @POST("user/signupAGR")
    Call<User> signupAgriculteur(@Body Map<String, Object> request);

    @PUT("user/updatepass/{email}/{newPassword}")
    Call<String> updatePasswordByEmail(@Path("email") String email, @Path("newPassword") String newPassword);

    @PUT("user/upapi/{apiId}")
    Call<ResponseBody> updateApiculteurById(@Path("apiId") long apiId, @Body Apiculteur updatedApiculteur);


    @PUT("user/upagri/{agriId}")
    Call<ResponseBody> updateAgriculteurById( @Path("agriId") long apiId, @Body Agriculteur updatedAgriculteur);

    @DELETE("user/del/{apiId}")
    Call<Void> deleteuserById(@Path("apiId") long apiId);

    @GET("user/api")
    Call<List<Apiculteur>> getApiculteurs();

    @GET("user/checkEmail/{email}")
    Call<Void> checkEmailExistence(@Path("email") String email);

    @PUT("user/activate/{id}")
    Call<Apiculteur> activateApiculteur(@Path("id") Long apiculteurId);

    @PUT("user/deactivate/{id}")
    Call<Apiculteur> deactivateApiculteur(@Path("id") Long apiculteurId);

//------------------------------------------------------------------------------------------

    @POST("ruche/createRuche/{apiId}")
    Call<Ruche> createRuche(@Body Ruche ruche, @Path("apiId") Long apiId);

    @PUT("ruche/updateRuche/{id}")
    Call<Ruche> updateRuche(@Path("id") Long id, @Body Ruche updatedRuche);

    @DELETE("ruche/deleteRuche/{id}")
    Call<Void> deleteRuche(@Path("id") Long id);

    @GET("ruche/{id}")
    Call<Ruche> findRucheById(@Path("id") Long id);

    @GET("ruche/byapi/{apiculteurId}")
    Call<List<Ruche>> getRuchesByApiculteurId(@Path("apiculteurId") Long apiculteurId);

//------------------------------------------------------------------------------------------


    @GET("annonce")
    Call<List<Annonce>> getAllAnnonces();

    @GET("annonce/{id}")
    Call<Annonce> getAnnonceById(@Path("id") Long id);

    @Multipart
    @POST("annonce/createAnnonce/{agriId}")
    Call<Annonce> createAnnonce(
            @Path("agriId") Long agriId,
            @Part("title") RequestBody title,
            @Part("description") RequestBody description,
            @Part("date") RequestBody date,
            @Part MultipartBody.Part imageFile
    );

    @Multipart
    @PUT("annonce/updateAnnonce/{annonceId}")
    Call<Annonce> updateAnnonce(
            @Path("annonceId") Long annonceId,
            @Part("title") RequestBody title,
            @Part("description") RequestBody description,
            @Part MultipartBody.Part image
    );

    @DELETE("annonce/deleteAnnonce/{id}")
    Call<Void> deleteAnnonce(@Path("id") Long id);

    @GET("annonce/byagri/{agriId}")
    Call<List<Annonce>> getAnnoncesByAgriculteurId(@Path("agriId") Long agriId);

    @GET("annonce/search/{title}")
    Call<List<Annonce>> getAnnouncementsByName(@Path("title") String title);


    //------------------------------------------------api------------------------------------------------

    @GET("/channels/{channelId}/feeds.json")
    Call<ThingSpeakResponse> getChannelFeeds(@Path("channelId") String channelId, @Query("api_key") String apiKey, @Query("results") int results);
    @POST("/cap/add/{rucheId}")
    Call<Capteur> addCapteurByRucheId(@Path("rucheId") long rucheId, @Body Capteur capteur);

    @GET("cap/{rucheId}")
    Call<List<Capteur>> getCapteursByRucheId(@Path("rucheId") Long rucheId);

    @GET("cap")
    Call<List<Capteur>> getAllCapteurs();

    @POST("/notif/add/{apiculteurId}")
    Call<Notification> createNotificationByApiculteurId(@Path("apiculteurId") long apiculteurId, @Body Notification notification);

    @GET("/notif/all/{apiculteurId}")
    Call<List<Notification>> getNotificationsByApiculteurId(@Path("apiculteurId") long apiculteurId);

    @GET("/notif/count/{apiculteurId}")
    Call<Long> countNotificationsByApiculteurId(@Path("apiculteurId") long apiculteurId);

    //------------------------------------------------msgcontact------------------------------------------------
    @POST("msg/add")
    Call<Void> addMessage(@Body MessageRequest messageRequest);
    @GET("msg/{userId}")
    Call<List<MsgContact>> getMessagesForUser(@Path("userId") long userId);

    @GET("msg/{userId}/{otherPartyId}")
    Call<List<MsgContact>> getMessagesForUser2(@Path("userId") long userId,@Path("otherPartyId") long otherPartyId);

    //------------------------------------------------fav------------------------------------------------
    @POST("/annonceFav/add/{apiculteurId}/{agriculteurId}")
    Call<AnnonceFav> addAnnonceFav(@Path("apiculteurId") Long apiculteurId, @Path("agriculteurId") Long agriculteurId,@Body AnnonceFav annonceFav);

    @DELETE("/annonceFav/del/{annonceid}")
    Call<Void> deleteAnnonceFav(@Path("annonceid") Long annfavId);

    @GET("/annonceFav/{apiId}")
    Call<List<AnnonceFav>> findByApiculteurId(@Path("apiId") Long apiId);

    //------------------------------------------------notes------------------------------------------------
    @GET("/notes/{rucheId}")
    Call<List<Notes>> getNotesByRucheId(@Path("rucheId") Long rucheId);

    @POST("/notes/add/{rucheId}")
    Call<Notes> addNoteByRucheId(@Path("rucheId") Long rucheId, @Body Notes note);

    @PUT("/notes/update/{noteId}")
    Call<Notes> updateNote(@Path("noteId") Long noteId, @Body Notes note);

    @DELETE("/notes/delete/{noteId}")
    Call<Void> deleteNote(@Path("noteId") Long noteId);
}
