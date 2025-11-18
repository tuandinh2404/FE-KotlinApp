package com.example.chumm.core.network.RetrofitClient

import com.example.chumm.core.network.interceptor.AuthInterceptor
import com.example.chumm.core.network.token.MyRefreshTokenProvider
import com.example.chumm.core.network.token.RefreshTokenProvider
import com.example.chumm.core.network.ApiConfig
import com.example.chumm.core.storage.TokenManager
import com.example.chumm.features.auth.data.AuthApi
import com.example.chumm.features.feed.data.FeedApi
import com.example.chumm.features.posts.data.PostsApi
import com.example.chumm.features.profile.data.UserApi
import com.example.chumm.features.tweet.data.TweetApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RetrofitClient {

    @Provides
    @Singleton
    fun provideRefreshTokenProvider(tokenManager: TokenManager): RefreshTokenProvider {
        return MyRefreshTokenProvider(tokenManager)
    }


    @Provides
    @Singleton
    fun provideOkHttpClient(
        tokenManager : TokenManager,
        refreshTokenProvider: RefreshTokenProvider
    ): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(AuthInterceptor(tokenManager, refreshTokenProvider))
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(ApiConfig.API_BASE)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }


    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }
    @Provides
    @Singleton
    fun provideFeedApi(retrofit: Retrofit): FeedApi {
        return retrofit.create(FeedApi::class.java)
    }
    @Provides
    @Singleton
    fun providePostApi(retrofit: Retrofit): PostsApi {
        return retrofit.create(PostsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideTweetApi(retrofit: Retrofit): TweetApi {
        return retrofit.create(TweetApi::class.java)
    }


    @Provides
    @Singleton
    fun privideProfileApi(retrofit: Retrofit): UserApi {
        return retrofit.create(UserApi::class.java)
    }

}