import { ref, computed } from 'vue'

const locale = ref(localStorage.getItem('lang') || 'en')

const t = computed(() => translations[locale.value])

function setLocale(lang) {
    locale.value = lang
    localStorage.setItem('lang', lang)
}

const translations = {
    en: {
        // Header
        login: 'Log In', signup: 'Sign Up', dashboard: 'Dashboard', logout: 'Log Out',
        //login
        welcomeBack: 'Welcome back', loginDesc:'Sign in to your VerbaFix account',
        username:'Username', usernameDesc:'Enter your username', password:'Password', passwordDesc: 'Enter your password',
        signingIn:'⏳ Signing in...', dontHaveAcc:'Don\'t have an account?',
        //registration
        createAcc: 'Create account', signupDesc:'Start improving your speech today',
        usernameDescSignup:'Choose a username', passwordDescSignup: 'Create a password',
        emailDesc:'Enter your email', confirmPassword: 'Confirm Password',
        confirmPasswordDesc:'Repeat your password',
        signingUp:'⏳ Signing up...', alreadyHaveAcc:'Already have an account?',
        // Home
        heroTitle: 'Speech Analysis Powered by AI',
        heroDesc: 'Upload or record your audio — VerbaFix will detect filler words, stutters and pauses, and generate a detailed report',
        uploadTab: '📂 Upload File', recordTab: '🎙️ Record Audio',
        dragDrop: 'Drag & drop or', browse: 'browse file',
        formats: 'MP3, WAV, MP4 · up to 500 MB',
        analyze: '🔍 Analyze Speech', processing: '⏳ Processing...',
        remove: '✕ Remove', startRec: '🎙️ Start Recording', stopRec: '⏹ Stop Recording',
        reRecord: '🔄 Re-record', recReady: '✅ Recording ready', pressRec: 'Press button to start recording',
        recording: 'Recording... ',
        features: [
            { icon: '🔎', title: 'Filler Words', desc: 'Detects "um", "uh", "like" and other filler words with exact count and position' },
            { icon: '⏸️', title: 'Pauses & Stutters', desc: 'Analyzes pause duration and frequency, detects stuttering patterns' },
            { icon: '📊', title: 'Detailed Report', desc: 'Get a PDF report with full statistics and recommendations to improve your speech' },
            { icon: '✨', title: 'Audio Cleanup', desc: 'Automatically removes noise and filler words, producing an enhanced version of your recording' },
        ],
        // Dashboard
        myDashboard: 'My Dashboard', dashDesc: 'Manage and review your speech analyses',
        newAnalysis: '+ New Analysis', recentAnalyses: 'Recent Analyses',
        noAnalyses: '🎙️ No analyses yet. Upload your first file on the',
        homepage: 'Homepage', viewReport: 'View Report →',
        fillers: 'fillers', pauses: 'pauses',
        totalAnalyses: 'Total Analyses', fillersFound: 'Filler Words Found',
        pausesDetected: 'Pauses Detected', filesCleaned: 'Files Cleaned',
        // Analysis
        backToDash: '← Back to Dashboard', analysisReport: 'Analysis Report',
        downloadPdf: '⬇ Download PDF', cleanAudio: '✨ Clean Audio',
        cleaning: '⏳ Cleaning...', downloadCleaned: '⬇ Download Cleaned',
        fillerWords: 'Filler Words', longPauses: 'Long Pauses',
        speechDuration: 'Speech Duration', repetitions: 'Repetitions',
        listen: '🎧 Listen', original: 'Original recording', cleaned: 'Cleaned recording',
        transcript: '📝 Transcript', noTranscript: 'Transcript will appear here after analysis...',
        fillerSection: '🔎 Filler Words', noFillers: 'No filler words detected yet',
        recommendations: '💡 Recommendations',
        // Profile
        editProfile: 'Edit Profile', newUsername: 'New Username',
        newUsernameDesc: 'Create your new username', currentPassword: 'Current Password',
        currentPasswordDesc: 'Required to change password', newPassword: 'New Password',
        saveChanges: 'Save Changes', newPasswordDesc: 'Leave blank to keep current', saving: 'Saving...',
        // Admin
        adminDashboard: 'Admin Dashboard', adminDashboardDesc: 'Manage users and filler words',
        users: 'Users', statistics: 'Statistics', monthlyActivity: 'Monthly Activity',
        totalUsers: 'Total Users', totalAudios: 'Total Analyses',
        newUsersMonth: 'New Users (month)', newAudiosMonth: 'New Analyses (month)',
        noUsers: 'No users found',
        addFillerWord: 'Add Filler Word', wordLabel: 'Word', languageLabel: 'Language',
        wordPlaceholder: 'e.g. basically', addBtn: '+ Add', failedAdd: 'Failed to add word',
        noFillerWords: 'No filler words yet. Add your first one above!',
        active: '✅ Active', inactive: '❌ Inactive', deleteBtn: '🗑 Delete',
        roleLabel: 'Role', activeLabel: 'Active', actionsLabel: 'Actions', totalCleaned: 'Totoal Cleaned',
    },
    ru: {
        // Header
        login: 'Войти', signup: 'Регистрация', dashboard: 'Дэшборд', logout: 'Выйти',
        //login
        welcomeBack: 'С возвращением', loginDesc:'Войти в свой VerbaFix аккаунт',
        username:'Имя пользователя', usernameDesc:'Введите свое имя пользователя', password:'Пароль', passwordDesc: 'Введите свой пароль',
        signingIn:'⏳ Вход выполняется...', dontHaveAcc:'Еще нет аккаунта?',
        //registration
        createAcc: 'Создайте аккаунт', signupDesc:'Начните улучшать свою речь прямо сейчас',
        usernameDescSignup:'Выберите имя пользователя', passwordDescSignup: 'Создайте пароль',
        emailDesc:'Введите свой email', confirmPassword: 'Подтвердите пароль',
        confirmPasswordDesc:'Повторите свой пароль',
        signingUp:'⏳ Регистрация выполняется...', alreadyHaveAcc:'Уже есть аккаунт?',
        // Home
        heroTitle: 'Анализ речи на базе ИИ',
        heroDesc: 'Загрузите или запишите аудио — VerbaFix обнаружит слова-паразиты, паузы и заикания, и создаст подробный отчёт',
        uploadTab: '📂 Загрузить файл', recordTab: '🎙️ Записать аудио',
        dragDrop: 'Перетащите файл или', browse: 'выберите файл',
        formats: 'MP3, WAV, MP4 · до 500 МБ',
        analyze: '🔍 Анализировать речь', processing: '⏳ Обработка...',
        remove: '✕ Удалить', startRec: '🎙️ Начать запись', stopRec: '⏹ Остановить запись',
        reRecord: '🔄 Перезаписать', recReady: '✅ Запись готова', pressRec: 'Нажмите кнопку для начала записи',
        recording: 'Запись идет... ',
        features: [
            { icon: '🔎', title: 'Слова-паразиты', desc: 'Определяет "эм", "ну", "типа" и другие слова-паразиты с точным количеством и позицией' },
            { icon: '⏸️', title: 'Паузы и заикания', desc: 'Анализирует длительность и частоту пауз, определяет паттерны заикания' },
            { icon: '📊', title: 'Подробный отчёт', desc: 'Получите PDF-отчёт с полной статистикой и рекомендациями по улучшению речи' },
            { icon: '✨', title: 'Очистка аудио', desc: 'Автоматически убирает шум и слова-паразиты, создавая улучшенную версию записи' },
        ],
        // Dashboard
        myDashboard: 'Мой дашборд', dashDesc: 'Управляйте и просматривайте свои анализы речи',
        newAnalysis: '+ Новый анализ', recentAnalyses: 'Последние анализы',
        noAnalyses: '🎙️ Нет анализов. Загрузите первый файл на',
        homepage: 'Главной странице', viewReport: 'Смотреть отчёт →',
        fillers: 'слов-паразитов', pauses: 'пауз',
        totalAnalyses: 'Всего анализов', fillersFound: 'Слов-паразитов найдено',
        pausesDetected: 'Пауз обнаружено', filesCleaned: 'Файлов очищено',
        // Analysis
        backToDash: '← Назад к дашборду', analysisReport: 'Отчёт анализа',
        downloadPdf: '⬇ Скачать PDF', cleanAudio: '✨ Очистить аудио',
        cleaning: '⏳ Очищаем...', downloadCleaned: '⬇ Скачать очищенное',
        fillerWords: 'Слова-паразиты', longPauses: 'Длинные паузы',
        speechDuration: 'Длительность речи', repetitions: 'Повторения',
        listen: '🎧 Прослушать', original: 'Оригинальная запись', cleaned: 'Очищенная запись',
        transcript: '📝 Транскрипция', noTranscript: 'Транскрипция появится здесь после анализа',
        fillerSection: '🔎 Слова-паразиты', noFillers: 'Слов-паразитов не обнаружено',
        recommendations: '💡 Рекомендации',
        // Profile
        editProfile: 'Редактировать Профиль', newUsername: 'Новое имя пользователя',
        newUsernameDesc: 'Выберите новое имя пользователя', currentPassword: 'Текущий пароль',
        currentPasswordDesc: 'Обязательно чтобы поменять пароль', newPassword: 'Новый пароль',
        saveChanges: 'Сохранить изменения', newPasswordDesc: 'Оставьте пустым чтоб сохранить текущий пароль', saving: 'Идет сохранение...',
        // Admin
        adminDashboard: 'Панель администратора', adminDashboardDesc: 'Управление пользователями и словами-паразитами',
        users: 'Пользователи', statistics: 'Статистика', monthlyActivity: 'Активность за месяц',
        totalUsers: 'Всего пользователей', totalAudios: 'Всего анализов',
        newUsersMonth: 'Новых пользователей (месяц)', newAudiosMonth: 'Новых анализов (месяц)',
        noUsers: 'Пользователи не найдены',
        addFillerWord: 'Добавить слово-паразит', wordLabel: 'Слово', languageLabel: 'Язык',
        wordPlaceholder: 'например: короче', addBtn: '+ Добавить', failedAdd: 'Не удалось добавить слово',
        noFillerWords: 'Слов-паразитов нет. Добавьте первое выше!',
        active: '✅ Активно', inactive: '❌ Неактивно', deleteBtn: '🗑 Удалить',
        roleLabel: 'Роль', activeLabel: 'Статус', actionsLabel: 'Действия', totalCleaned: 'Всего Очищено',
    }
}

export function useLocale() {
    return { locale, t, setLocale }
}
