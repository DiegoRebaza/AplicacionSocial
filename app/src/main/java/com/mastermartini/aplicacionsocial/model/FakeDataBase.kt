package com.mastermartini.aplicacionsocial.model

object FakeDatabase {

    private val usuarios = mutableListOf(
        Usuario("Antonia Jara", "antonia@test.com", "123456"),
        Usuario("Diego Rebaza", "diego@test.com", "123456"),
        Usuario("profe", "admin@test.com", "123456", Rol.ADMIN),
    )

    // Insercion de cursos
    val cursosPosibles = listOf(
        Curso(
            id = 1,
            titulo = "Curso de Kotlin",
            descripcion = "Introducción a Kotlin",
            duracion = "10:00",
            categoria = "Programación",
            estado = EstadoCurso.APROBADO,
            videoUri = "https://youtube.com", // <-- Usa enlaces o IDs de YouTube aquí
            autor = "admin@ejemplo.com"
        )
        ,
        Curso(
            2,
            "Bases de Helado Artesanal",
            "Técnicas de elaboración de gelato italiano.",
            "20 min",
            Categoria.HELADERIA
        ),
        Curso(
            3,
            "Soluciones de Menú",
            "Optimizando tiempos con insumos de alta calidad.",
            "25 min",
            Categoria.FOOD_SERVICE
        ),
        Curso(
            4,
            "Chocolatería y Empaque",
            "Técnicas de templado y exhibición para ventas.",
            "30 min",
            Categoria.RETAIL
        )
    )

    // Insercion de recetas iniciales
    private val recetas = mapOf(
        1 to Receta(
            titulo = "Pastelería de Vitrina",
            ingredientes = listOf(
                "500g de Crema Master Martini",
                "200g de Azúcar",
                "1 Bizcocho base",
                "Frutos rojos para decorar"
            ),
            pasos = listOf(
                "Batir la crema Master Martini a punto nieve.",
                "Cortar el bizcocho en 3 capas.",
                "Rellenar, cubrir y decorar con frutos rojos frescos."
            )
        ),
        2 to Receta(
            titulo = "Bases de Helado Artesanal",
            ingredientes = listOf(
                "1kg Base de Gelato Master Martini",
                "2.5 Litros de Leche entera",
                "150g de Pasta aromatizante"
            ),
            pasos = listOf(
                "Mezclar la base Master Martini con la leche.",
                "Llevar a la mantecadora a -8°C.",
                "Extraer y decorar en cubeta."
            )
        ),
        3 to Receta(
            titulo = "Soluciones de Menú",
            ingredientes = listOf(
                "1kg de Margarina Master Martini",
                "500g de Harina",
                "10g de Sal",
                "Agua"
            ),
            pasos = listOf(
                "Amasar harina, sal y agua.",
                "Empastar con la margarina Master Martini.",
                "Dar 3 vueltas simples, refrigerar y hornear."
            )
        ),
        4 to Receta(
            titulo = "Chocolatería y Empaque",
            ingredientes = listOf(
                "1kg de Chocolate Caravella (Master Martini)",
                "Termómetro de cocina",
                "Moldes de policarbonato"
            ),
            pasos = listOf(
                "Fundir el chocolate Caravella a 45°C.",
                "Enfriar a 27°C sobre mármol.",
                "Subir a 31°C y verter sobre los moldes."
            )
        )
    )

    private val recetaPorDefecto = Receta(
        titulo = "Nueva Receta",
        ingredientes = listOf("Ingredientes definidos por el creador del video."),
        pasos = listOf("Sigue las instrucciones del video.")
    )

    // Agarra recetaPorDefecto y la convierte en una funcion usable sin necesidad de escribir tanto codigo
    fun recetaDe(cursoId: Int): Receta = recetas[cursoId] ?: recetaPorDefecto

    fun registrar(usuario: Usuario): Boolean {
        if (usuarios.any { it.email == usuario.email }) return false
        return usuarios.add(usuario)
    }

    // Devuelve el usuario si las credenciales son correctas, o null
    fun login(email: String, password: String): Usuario? =
        usuarios.firstOrNull { it.email == email && it.password == password }

    fun buscarPorEmail(email: String): Usuario? =
        usuarios.firstOrNull { it.email == email }
}
