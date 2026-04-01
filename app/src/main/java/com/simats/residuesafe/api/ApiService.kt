package com.simats.residuesafe.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST("/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("/admin-login")
    suspend fun adminLogin(@Body request: LoginRequest): Response<AdminLoginResponse>

    @POST("/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<RegisterResponse>

    @POST("/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<RegisterResponse>

    @POST("/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<RegisterResponse>

    @POST("/add-animal")
    suspend fun addAnimal(@Body request: AddAnimalRequest): Response<RegisterResponse>

    @GET("/all-animals/{user_id}")
    suspend fun getAllAnimals(@Path("user_id") userId: Int): Response<AnimalListResponse>

    @POST("/add-treatment")
    suspend fun addTreatment(@Body request: AddTreatmentRequest): Response<AddTreatmentResponse>

    @GET("/withdrawal-status/{user_id}")
    suspend fun getWithdrawalStatus(@Path("user_id") userId: Int): Response<WithdrawalStatusResponse>

    @GET("/dashboard-summary/{user_id}")
    suspend fun getDashboardSummary(@Path("user_id") userId: Int): Response<DashboardSummaryResponse>

    @GET("/treatment-history/{user_id}")
    suspend fun getTreatmentHistory(
        @Path("user_id") userId: Int,
        @retrofit2.http.Query("type") animalType: String? = null
    ): Response<TreatmentHistoryResponse>

    @POST("/farmer/update-profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<BaseResponse>

    @retrofit2.http.HTTP(method = "DELETE", path = "/farmer/delete-account", hasBody = true)
    suspend fun deleteAccount(@Body request: DeleteAccountRequest): Response<BaseResponse>

    @POST("/farmer/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<BaseResponse>

    @GET("/get-alerts/{user_id}")
    suspend fun getAlerts(@Path("user_id") userId: Int): Response<AlertResponse>

    @GET("/admin/dashboard")
    suspend fun getAdminDashboard(): Response<AdminDashboardResponse>

    @GET("/admin/all-farms")
    suspend fun getAllFarms(@retrofit2.http.Query("search") search: String? = null): Response<AdminFarmListResponse>

    @GET("/admin/drugs")
    suspend fun getAllDrugs(): Response<DrugListResponse>

    @POST("/admin/add-drug")
    suspend fun addDrug(@Body request: AddDrugRequest): Response<RegisterResponse>

    @retrofit2.http.PUT("/admin/edit-drug")
    suspend fun editDrug(@Body request: EditDrugRequest): Response<RegisterResponse>

    @POST("/admin/update-profile-full")
    suspend fun updateAdminProfile(@Body request: AdminUpdateProfileRequest): Response<AdminDashboardResponse>

    @POST("/admin/change-password")
    suspend fun adminChangePassword(@Body request: ChangePasswordRequest): Response<BaseResponse>
}
