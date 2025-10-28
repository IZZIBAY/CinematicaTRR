// Звуковые эффекты для CINEMATICA TRIO
class SoundManager {
    constructor() {
        this.sounds = {
            purchase: new Audio('https://assets.mixkit.co/active_storage/sfx/2000/2000-preview.mp3'), // Звук покупки
            success: new Audio('https://assets.mixkit.co/active_storage/sfx/2018/2018-preview.mp3'), // Успех
            error: new Audio('https://assets.mixkit.co/active_storage/sfx/2955/2955-preview.mp3'), // Ошибка
            click: new Audio('https://assets.mixkit.co/active_storage/sfx/2568/2568-preview.mp3'), // Клик
            hover: new Audio('https://assets.mixkit.co/active_storage/sfx/2571/2571-preview.mp3'), // Наведение
            notification: new Audio('https://assets.mixkit.co/active_storage/sfx/2354/2354-preview.mp3') // Уведомление
        };
        
        // Фоновая музыка - плейлист атмосферных треков
        this.musicTracks = [
            'https://cdn.pixabay.com/audio/2022/05/27/audio_1808fbf07a.mp3', // Epic Cinematic
            'https://cdn.pixabay.com/audio/2022/03/10/audio_4e937a6a20.mp3', // Ambient Cinematic
            'https://cdn.pixabay.com/audio/2021/08/04/audio_bb630cc098.mp3', // Cinematic Atmospheric
            'https://cdn.pixabay.com/audio/2023/02/28/audio_550d815fa5.mp3', // Cinematic Documentary
            'https://cdn.pixabay.com/audio/2022/10/25/audio_c6c3e89948.mp3'  // Ambient Mystery
        ];
        
        this.currentTrackIndex = 0;
        this.bgMusic = new Audio(this.musicTracks[this.currentTrackIndex]);
        this.bgMusic.loop = false; // Отключаем loop для одного трека
        this.bgMusic.volume = 0.2; // Тихая фоновая музыка
        
        // Автоматическое переключение треков
        this.bgMusic.addEventListener('ended', () => {
            this.nextTrack();
        });
        
        // Состояние музыки из localStorage
        this.musicEnabled = localStorage.getItem('bgMusicEnabled') !== 'false';
        this.musicVolume = parseFloat(localStorage.getItem('bgMusicVolume') || '0.2');
        this.currentTrackIndex = parseInt(localStorage.getItem('currentTrackIndex') || '0');
        const savedTime = parseFloat(localStorage.getItem('currentMusicTime') || '0');
        
        this.bgMusic.volume = this.musicVolume;
        
        // Устанавливаем громкость для эффектов
        Object.values(this.sounds).forEach(sound => {
            sound.volume = 0.3;
        });
        
        // Восстанавливаем позицию трека
        if (savedTime > 0 && this.musicEnabled) {
            this.bgMusic.currentTime = savedTime;
        }
        
        // Сохраняем текущее время воспроизведения
        setInterval(() => {
            if (!this.bgMusic.paused) {
                localStorage.setItem('currentMusicTime', this.bgMusic.currentTime);
                localStorage.setItem('currentTrackIndex', this.currentTrackIndex);
            }
        }, 1000);
        
        // Автозапуск музыки при первом взаимодействии
        this.musicStarted = localStorage.getItem('musicStarted') === 'true';
        if (!this.musicStarted) {
            this.initAutoPlay();
        } else if (this.musicEnabled) {
            // Автоматически продолжаем воспроизведение
            this.bgMusic.play().catch(e => console.log('Autoplay prevented:', e));
        }
    }
    
    initAutoPlay() {
        const startMusic = () => {
            if (!this.musicStarted && this.musicEnabled) {
                this.bgMusic.play().catch(e => console.log('Autoplay prevented:', e));
                this.musicStarted = true;
                localStorage.setItem('musicStarted', 'true');
            }
            // Удаляем слушатели после первого запуска
            document.removeEventListener('click', startMusic);
            document.removeEventListener('keydown', startMusic);
        };
        
        document.addEventListener('click', startMusic);
        document.addEventListener('keydown', startMusic);
    }
    
    play(soundName) {
        if (this.sounds[soundName]) {
            // Останавливаем звук если он уже играет
            this.sounds[soundName].currentTime = 0;
            this.sounds[soundName].play().catch(e => console.log('Sound play error:', e));
        }
    }
    
    playPurchase() {
        this.play('purchase');
    }
    
    playSuccess() {
        this.play('success');
    }
    
    playError() {
        this.play('error');
    }
    
    playClick() {
        this.play('click');
    }
    
    playHover() {
        this.play('hover');
    }
    
    playNotification() {
        this.play('notification');
    }
    
    // Управление фоновой музыкой
    toggleMusic() {
        if (this.bgMusic.paused) {
            this.bgMusic.play().catch(e => console.log('Play error:', e));
            this.musicEnabled = true;
            this.musicStarted = true;
            localStorage.setItem('musicStarted', 'true');
        } else {
            this.bgMusic.pause();
            this.musicEnabled = false;
        }
        localStorage.setItem('bgMusicEnabled', this.musicEnabled);
        return this.musicEnabled;
    }
    
    setMusicVolume(volume) {
        this.musicVolume = Math.max(0, Math.min(1, volume));
        this.bgMusic.volume = this.musicVolume;
        localStorage.setItem('bgMusicVolume', this.musicVolume);
    }
    
    isMusicPlaying() {
        return !this.bgMusic.paused;
    }
    
    nextTrack() {
        this.currentTrackIndex = (this.currentTrackIndex + 1) % this.musicTracks.length;
        const wasPlaying = !this.bgMusic.paused;
        const currentVolume = this.bgMusic.volume;
        
        this.bgMusic.src = this.musicTracks[this.currentTrackIndex];
        this.bgMusic.volume = currentVolume;
        
        localStorage.setItem('currentTrackIndex', this.currentTrackIndex);
        localStorage.setItem('currentMusicTime', '0');
        
        if (wasPlaying) {
            this.bgMusic.play().catch(e => console.log('Play error:', e));
        }
    }
    
    previousTrack() {
        this.currentTrackIndex = (this.currentTrackIndex - 1 + this.musicTracks.length) % this.musicTracks.length;
        const wasPlaying = !this.bgMusic.paused;
        const currentVolume = this.bgMusic.volume;
        
        this.bgMusic.src = this.musicTracks[this.currentTrackIndex];
        this.bgMusic.volume = currentVolume;
        
        localStorage.setItem('currentTrackIndex', this.currentTrackIndex);
        localStorage.setItem('currentMusicTime', '0');
        
        if (wasPlaying) {
            this.bgMusic.play().catch(e => console.log('Play error:', e));
        }
    }
}

// Создаем глобальный экземпляр
const soundManager = new SoundManager();

// Экспортируем для использования в других скриптах
window.soundManager = soundManager;

