package app.dsm.fitai.data.repository

import android.util.Log
import app.dsm.fitai.data.local.dao.RoutineDao
import app.dsm.fitai.data.local.mapper.toDomain
import app.dsm.fitai.data.local.mapper.toEntity
import app.dsm.fitai.data.local.mapper.toRoomStructure
import app.dsm.fitai.data.firebase.RoutineFirestore
import app.dsm.fitai.data.remote.dto.GenerateRoutineResponseDto
import app.dsm.fitai.data.remote.mapper.toDomain
import app.dsm.fitai.domain.model.Routine
import app.dsm.fitai.domain.repository.RoutineRepository
import com.google.ai.client.generativeai.GenerativeModel
import com.google.gson.Gson
import java.util.Date
import javax.inject.Inject

class GeminiRoutineRepositoryImpl @Inject constructor(
    private val generativeModel: GenerativeModel,
    private val routineFirestore: RoutineFirestore,
    private val routineDao: RoutineDao,
    private val gson: Gson
) : RoutineRepository {

    override suspend fun generateRoutine(
        userId: String,
        objective: String,
        experienceLevel: String,
        daysPerWeek: Int,
        sessionDuration: Int
    ): Routine {
        val prompt = """
            Eres un experto entrenador personal. Genera una rutina de entrenamiento profesional en formato JSON.
            
            Parámetros del usuario:
            - Objetivo: $objective
            - Nivel: $experienceLevel
            - Días por semana: $daysPerWeek
            - Duración de sesión: $sessionDuration minutos
            
            Responde ÚNICAMENTE con un objeto JSON válido que siga exactamente esta estructura:
            {
              "success": true,
              "routine": {
                "name": "Nombre de la Rutina",
                "objective": "$objective",
                "days": [
                  {
                    "dayName": "Día 1: Empuje",
                    "exercises": [
                      { "name": "Press Banca", "muscleGroup": "Pecho", "sets": 3, "reps": "12", "restTime": 90, "suggestedWeight": 40.0 }
                    ]
                  }
                ]
              }
            }
        """.trimIndent()

        return try {
            val response = generativeModel.generateContent(prompt)
            val responseText = response.text ?: throw Exception("Gemini devolvió una respuesta vacía")
            
            Log.d("GeminiResponse", "Respuesta de Gemini: $responseText")
            
            // Limpiar markdown si existe
            val cleanJson = responseText.replace(Regex("```json|```"), "").trim()
            
            val dto = gson.fromJson(cleanJson, GenerateRoutineResponseDto::class.java)
            
            if (dto?.routine == null) {
                Log.e("GeminiResponse", "Error al parsear JSON o routine es nula. JSON: $cleanJson")
                throw Exception("Error al parsear la rutina de Gemini")
            }

            val routine = dto.routine.toDomain().copy(
                userId = userId,
                createdAt = Date(),
                isActive = true
            )
            
            saveRoutine(routine)
            routine
        } catch (e: Exception) {
            Log.e("GeminiResponse", "Error en generateRoutine: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    override suspend fun generateDefaultRoutine(userId: String, objective: String): Routine {
        return generateRoutine(userId, objective, "Intermedio", 3, 60)
    }

    override suspend fun getRoutine(userId: String): Routine? {
        val localRoutine = routineDao.getActiveRoutineWithDetails(userId)
        if (localRoutine != null) return localRoutine.toDomain()
        
        val remoteRoutine = routineFirestore.getRoutine(userId)
        if (remoteRoutine != null) {
            saveRoutine(remoteRoutine)
            return remoteRoutine
        }
        return null
    }

    override suspend fun saveRoutine(routine: Routine) {
        val routineEntity = routine.toEntity()
        val (days, exercises, baseExercises) = routine.toRoomStructure(routineEntity.id)
        
        routineDao.saveFullRoutine(
            routine = routineEntity,
            days = days,
            exercises = exercises,
            baseExercises = baseExercises
        )
        routineFirestore.saveRoutine(routine)
    }
}
