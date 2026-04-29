/* NexHire — App JavaScript */

/**
 * Show a beautiful toast notification
 * @param {string} text - Message to show
 * @param {string} type - 'success', 'error', 'info', or 'warning'
 */
function showToast(text, type = 'success') {
    let background = 'linear-gradient(to right, #4f46e5, #818cf8)'; // Indigo (default)
    if (type === 'error') background = 'linear-gradient(to right, #ef4444, #f87171)'; // Red
    if (type === 'warning') background = 'linear-gradient(to right, #f59e0b, #fbbf24)'; // Amber
    if (type === 'info') background = 'linear-gradient(to right, #3b82f6, #60a5fa)'; // Blue

    Toastify({
        text: text,
        duration: 4000,
        close: true,
        gravity: "top", // `top` or `bottom`
        position: "right", // `left`, `center` or `right`
        stopOnFocus: true, // Prevents dismissing of toast on hover
        style: {
            background: background,
            borderRadius: "12px",
            boxShadow: "0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05)",
            fontFamily: "'Sora', sans-serif",
            fontWeight: "600",
            fontSize: "0.9rem"
        },
        onClick: function(){} // Callback after click
    }).showToast();
}

document.addEventListener('DOMContentLoaded', function () {

    // Theme Toggle Logic
    const themeToggle = document.getElementById('themeToggle');
    const sunIcon = document.getElementById('sunIcon');
    const moonIcon = document.getElementById('moonIcon');
    const html = document.documentElement;

    function updateThemeIcons(theme) {
        if (theme === 'dark') {
            sunIcon.style.display = 'block';
            moonIcon.style.display = 'none';
        } else {
            sunIcon.style.display = 'none';
            moonIcon.style.display = 'block';
        }
    }

    // Initialize icons
    const currentTheme = html.getAttribute('data-theme');
    updateThemeIcons(currentTheme);

    if (themeToggle) {
        themeToggle.addEventListener('click', () => {
            const newTheme = html.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
            html.setAttribute('data-theme', newTheme);
            localStorage.setItem('theme', newTheme);
            updateThemeIcons(newTheme);
        });
    }

    // Toast notifications from backend flash attributes
    const successMsg = document.querySelector('[data-toast-success]')?.getAttribute('data-toast-success');
    const errorMsg = document.querySelector('[data-toast-error]')?.getAttribute('data-toast-error');
    const warningMsg = document.querySelector('[data-toast-warning]')?.getAttribute('data-toast-warning');
    const infoMsg = document.querySelector('[data-toast-info]')?.getAttribute('data-toast-info');

    if (successMsg) showToast(successMsg, 'success');
    if (errorMsg) showToast(errorMsg, 'error');
    if (warningMsg) showToast(warningMsg, 'warning');
    if (infoMsg) showToast(infoMsg, 'info');

    // Auto-dismiss alerts after 5 seconds (legacy fallback)
    document.querySelectorAll('.alert').forEach(function (alert) {
        setTimeout(function () {
            alert.style.opacity = '0';
            alert.style.transform = 'translateY(-10px)';
            setTimeout(function () { alert.remove(); }, 300);
        }, 5000);
    });

    // Notification bell toggle (using hover in CSS, but let's add click for mobile)
    const bellBtn = document.querySelector('.notification-bell');
    if (bellBtn) {
        bellBtn.addEventListener('click', function (e) {
            const dropdown = this.querySelector('.notification-dropdown');
            if (window.innerWidth < 768) {
                dropdown.style.display = dropdown.style.display === 'block' ? 'none' : 'block';
            }
        });
    }

    // Mark all notifications as read
    var markAllBtn = document.getElementById('markAllRead');
    if (markAllBtn) {
        markAllBtn.addEventListener('click', function () {
            var csrfToken = document.querySelector('meta[name="_csrf"]');
            var csrfHeader = document.querySelector('meta[name="_csrf_header"]');
            var headers = { 'Content-Type': 'application/json' };
            if (csrfToken && csrfHeader) {
                headers[csrfHeader.content] = csrfToken.content;
            }
            fetch('/api/notifications/read-all', { method: 'POST', headers: headers })
                .then(function () {
                    document.querySelectorAll('.notif-item.unread').forEach(function (item) {
                        item.classList.remove('unread');
                    });
                    var badge = document.querySelector('.notif-badge');
                    if (badge) badge.style.display = 'none';
                });
        });
    }

    // Confirm delete dialogs
    document.querySelectorAll('[data-confirm]').forEach(function (el) {
        el.addEventListener('click', function (e) {
            if (!confirm(el.getAttribute('data-confirm'))) {
                e.preventDefault();
            }
        });
    });

    // Mobile sidebar toggle
    var sidebarToggle = document.getElementById('sidebarToggle');
    var sidebar = document.querySelector('.sidebar');
    if (sidebarToggle && sidebar) {
        sidebarToggle.addEventListener('click', function () {
            sidebar.classList.toggle('mobile-open');
        });
    }

    // Animate stat numbers
    document.querySelectorAll('.stat-value[data-count]').forEach(function (el) {
        var target = parseInt(el.getAttribute('data-count'), 10);
        var duration = 1000;
        var start = 0;
        var startTime = null;
        function animate(timestamp) {
            if (!startTime) startTime = timestamp;
            var progress = Math.min((timestamp - startTime) / duration, 1);
            el.textContent = Math.floor(progress * target);
            if (progress < 1) requestAnimationFrame(animate);
            else el.textContent = target;
        }
        requestAnimationFrame(animate);
    });

    // File input label
    var fileInput = document.getElementById('resumeInput');
    var fileLabel = document.getElementById('fileLabel');
    if (fileInput && fileLabel) {
        fileInput.addEventListener('change', function () {
            if (fileInput.files.length > 0) {
                fileLabel.textContent = fileInput.files[0].name;
            }
        });
    }

    /* ---------- NProgress ---------- */
    if (typeof NProgress !== 'undefined') {
        NProgress.start();
        window.addEventListener('load', function() {
            NProgress.done();
        });
        document.addEventListener('click', function(e) {
            const target = e.target.closest('a');
            if (target && target.href && !target.href.includes('#') && target.target !== '_blank' && !target.hasAttribute('download')) {
                NProgress.start();
            }
        });
        document.addEventListener('submit', function() {
            NProgress.start();
        });
    }

    /* ---------- Intersection Observer (Fade in & Count up) ---------- */
    const observerOptions = {
        threshold: 0.1,
        rootMargin: "0px 0px -50px 0px"
    };

    const observer = new IntersectionObserver(function(entries, observer) {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                // Fade in
                if (entry.target.classList.contains('fade-in-section')) {
                    entry.target.classList.add('is-visible');
                    observer.unobserve(entry.target);
                }
                
                // Count up
                if (entry.target.classList.contains('count-up')) {
                    const target = parseInt(entry.target.getAttribute('data-target'), 10) || 0;
                    let start = 0;
                    const duration = 2000;
                    let startTime = null;

                    function animation(currentTime) {
                        if (startTime === null) startTime = currentTime;
                        const timeElapsed = currentTime - startTime;
                        const run = ease(timeElapsed, start, target, duration);
                        entry.target.textContent = Math.floor(run);
                        if (timeElapsed < duration) requestAnimationFrame(animation);
                        else entry.target.textContent = target;
                    }
                    
                    // ease-out cubic
                    function ease(t, b, c, d) {
                        t /= d;
                        t--;
                        return c*(t*t*t + 1) + b;
                    }

                    requestAnimationFrame(animation);
                    observer.unobserve(entry.target);
                }
            }
        });
    }, observerOptions);

    document.querySelectorAll('.fade-in-section, .count-up').forEach(el => observer.observe(el));

    /* ---------- Swipe to Save (Mobile) ---------- */
    document.querySelectorAll('.job-card.interactive').forEach(card => {
        let touchstartX = 0;
        let touchendX = 0;

        card.addEventListener('touchstart', e => {
            touchstartX = e.changedTouches[0].screenX;
        }, {passive: true});

        card.addEventListener('touchend', e => {
            touchendX = e.changedTouches[0].screenX;
            handleSwipe(card);
        }, {passive: true});

        function handleSwipe(cardEl) {
            if (touchendX > touchstartX + 80) { // Swiped right
                const jobId = cardEl.getAttribute('data-job-id');
                if (!jobId) return;

                // Create and show toast
                let toast = cardEl.querySelector('.swipe-toast');
                if (!toast) {
                    toast = document.createElement('div');
                    toast.className = 'swipe-toast';
                    toast.innerHTML = 'Saved &hearts;';
                    cardEl.appendChild(toast);
                }
                
                toast.classList.add('show');
                
                // Simulate fetch (assuming endpoint exists or will exist)
                fetch('/student/save-job/' + jobId, {
                    method: 'POST',
                    headers: {
                        'X-CSRF-TOKEN': document.querySelector('meta[name="_csrf"]')?.content
                    }
                }).catch(err => console.log(err));

                setTimeout(() => {
                    toast.classList.remove('show');
                }, 1500);
            }
        }
    });

    /* ---------- Onboarding Tour ---------- */
    if (document.querySelector('.dashboard-container') && !localStorage.getItem('tb_toured')) {
        // Basic vanilla JS tour
        const tourStep = document.createElement('div');
        tourStep.style.cssText = 'position:fixed;bottom:20px;right:20px;background:var(--bg-card);padding:20px;border-radius:var(--radius-lg);box-shadow:var(--shadow-xl);z-index:9999;max-width:300px;border:1px solid var(--primary);';
        tourStep.innerHTML = `
            <h4 style="margin-bottom:10px;font-family:'Sora',sans-serif">Welcome to NexHire!</h4>
            <p style="font-size:0.85rem;color:var(--text-secondary);margin-bottom:15px">Take a quick look around to see your new dashboard features, including live stats and interview tracking.</p>
            <div style="display:flex;justify-content:space-between">
                <button id="skipTour" class="btn btn-outline btn-sm">Skip</button>
                <button id="finishTour" class="btn btn-primary btn-sm">Got it!</button>
            </div>
        `;
        document.body.appendChild(tourStep);

        document.getElementById('finishTour').addEventListener('click', () => {
            localStorage.setItem('tb_toured', 'true');
            tourStep.remove();
        });
        document.getElementById('skipTour').addEventListener('click', () => {
            localStorage.setItem('tb_toured', 'true');
            tourStep.remove();
        });
    }

    /* ---------- Filter Chips Logic ---------- */
    document.querySelectorAll('.chip-close').forEach(btn => {
        btn.addEventListener('click', function() {
            const inputName = this.getAttribute('data-clear');
            if(inputName) {
                // Find input in the search form
                const form = document.getElementById('filterForm');
                if(form) {
                    const input = form.querySelector('[name="' + inputName + '"]');
                    if(input) {
                        if(input.type === 'checkbox' || input.type === 'radio') {
                            input.checked = false;
                        } else {
                            input.value = '';
                        }
                        form.submit();
                    }
                }
            }
        });
    });
});


         / *   - - - - - - - - - -   F l o a t i n g   A c t i o n s   L o g i c   - - - - - - - - - -   * / 
         c o n s t   s c r o l l T o T o p B t n   =   d o c u m e n t . g e t E l e m e n t B y I d ( ' s c r o l l T o T o p ' ) ; 
         i f   ( s c r o l l T o T o p B t n )   { 
                 w i n d o w . a d d E v e n t L i s t e n e r ( ' s c r o l l ' ,   ( )   = >   { 
                         i f   ( w i n d o w . p a g e Y O f f s e t   >   3 0 0 )   { 
                                 s c r o l l T o T o p B t n . s t y l e . d i s p l a y   =   ' f l e x ' ; 
                         }   e l s e   { 
                                 s c r o l l T o T o p B t n . s t y l e . d i s p l a y   =   ' n o n e ' ; 
                         } 
                 } ) ; 
 
                 s c r o l l T o T o p B t n . a d d E v e n t L i s t e n e r ( ' c l i c k ' ,   ( )   = >   { 
                         w i n d o w . s c r o l l T o ( {   t o p :   0 ,   b e h a v i o r :   ' s m o o t h '   } ) ; 
                 } ) ; 
         } 
 
         c o n s t   f l o a t i n g C h a t T o g g l e   =   d o c u m e n t . g e t E l e m e n t B y I d ( ' f l o a t i n g C h a t T o g g l e ' ) ; 
         i f   ( f l o a t i n g C h a t T o g g l e )   { 
                 f l o a t i n g C h a t T o g g l e . a d d E v e n t L i s t e n e r ( ' c l i c k ' ,   ( )   = >   { 
                         / /   T r i g g e r   e x i s t i n g   c h a t   m o d a l   o r   l o g i c 
                         c o n s t   c h a t M o d a l   =   d o c u m e n t . g e t E l e m e n t B y I d ( ' c h a t M o d a l ' ) ; 
                         i f   ( c h a t M o d a l )   { 
                                 c h a t M o d a l . s t y l e . d i s p l a y   =   ' b l o c k ' ; 
                                 / /   I f   i t ' s   a   s t u d e n t   d a s h b o a r d ,   m a y b e   w e   s h o w   a n   i n f o   m e s s a g e   i f   n o   c h a t   i s   a c t i v e 
                         }   e l s e   { 
                                 s h o w T o a s t ( ' O p e n   a n y   a p p l i c a t i o n   o r   j o b   t o   s t a r t   a   c o n v e r s a t i o n   w i t h   t h e   e m p l o y e r ! ' ,   ' i n f o ' ) ; 
                         } 
                 } ) ; 
         } 
  
 