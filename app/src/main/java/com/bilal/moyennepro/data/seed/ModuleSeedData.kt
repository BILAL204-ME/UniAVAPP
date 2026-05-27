package com.bilal.moyennepro.data.seed

import com.bilal.moyennepro.data.local.entity.ModuleEntity

object ModuleSeedData {
    fun getModules(): List<ModuleEntity> = listOf(
        // Semester 1
        ModuleEntity("s1_algo", "Algorithmique avancé et complexité", 1, 3, 0.33f, 0.67f, true, true),
        ModuleEntity("s1_arch_sys", "Architecture des systèmes évolués", 1, 2, 0.33f, 0.67f, false, true),
        ModuleEntity("s1_arch_bd", "Architecture et administration des BD", 1, 2, 0.33f, 0.67f, false, true),
        ModuleEntity("s1_bd_nqsql", "Bases de données NQSQL et BIG DATA", 1, 2, 0.33f, 0.67f, false, true),
        ModuleEntity("s1_gl", "Génie logiciel et gestion de projets", 1, 2, 0.33f, 0.67f, false, true),
        ModuleEntity("s1_anglais", "Anglais", 1, 1, 0.00f, 1.00f, false, false),
        ModuleEntity("s1_sia", "Systèmes d'informations avancés", 1, 2, 0.33f, 0.67f, false, true),
        ModuleEntity("s1_model_perf", "Modélisation et évaluation des performances des systèmes", 1, 3, 0.33f, 0.67f, true, true),

        // Semester 2
        ModuleEntity("s2_anglais", "Anglais", 2, 1, 0.00f, 1.00f, false, false),
        ModuleEntity("s2_bda", "Bases de données avancées", 2, 3, 0.33f, 0.67f, true, true),
        ModuleEntity("s2_conduite", "Conduite de projet et entreprenariat", 2, 2, 0.33f, 0.67f, true, false),
        ModuleEntity("s2_model_decision", "Modélisation et méthodes d'aide à la décision", 2, 2, 0.33f, 0.67f, true, false),
        ModuleEntity("s2_org_si", "Organisation et management des SI", 2, 2, 0.33f, 0.67f, true, false),
        ModuleEntity("s2_reseaux", "Réseaux et sécurité informatique", 2, 2, 0.33f, 0.67f, false, true),
        ModuleEntity("s2_struct_donnees", "Structures de données avancées", 2, 2, 0.33f, 0.67f, true, false),
        ModuleEntity("s2_tic", "TIC en Organisation", 2, 3, 0.33f, 0.67f, true, true),
    )
}
