const btn = document.getElementById("scrollToTopBtn");

function openLogTab(btn, filter = 'info') {
    const handlerId = btn?.dataset?.key || null;

    const params = new URLSearchParams();

    if (handlerId) {
        params.set('handlerId', handlerId);
    }

    params.set('filter', filter);

    window.open(`/logs?${params}`, '_blank');
}

window.onscroll = function () {
    if (document.body.scrollTop > 100 || document.documentElement.scrollTop > 100) {
        btn.style.display = "block";
    } else {
        btn.style.display = "none";
    }
};

btn.addEventListener("click", function () {
    window.scrollTo({ top: 0, behavior: "smooth" });
});

document.addEventListener('DOMContentLoaded', () => {
    const hoverTarget = document.getElementById('hoverTarget');
    const tooltipBox = document.getElementById('tooltipBox');

    if (!hoverTarget || !tooltipBox) return;

    let isPinned = false;
    let hideTimeout;

    function showTooltip() {
        clearTimeout(hideTimeout);

        const rect = hoverTarget.getBoundingClientRect();

        tooltipBox.style.top = rect.bottom + window.scrollY + 5 + 'px';
        tooltipBox.style.left = rect.left + window.scrollX + rect.width + 5 + 'px';

        tooltipBox.classList.add('show');
    }

    function hideTooltip() {
        clearTimeout(hideTimeout);

        hideTimeout = setTimeout(() => {
            if (!isPinned) {
                tooltipBox.classList.remove('show');
            }
        }, 200);
    }

    hoverTarget.addEventListener('mouseenter', showTooltip);
    hoverTarget.addEventListener('mouseleave', hideTooltip);

    tooltipBox.addEventListener('mouseenter', () => {
        clearTimeout(hideTimeout);
    });

    tooltipBox.addEventListener('mouseleave', hideTooltip);

    hoverTarget.addEventListener('click', (e) => {
        e.stopPropagation();

        isPinned = !isPinned;

        if (isPinned) {
            showTooltip();
        } else {
            hideTooltip();
        }
    });

    let targetScrollTop = 0;
    let currentScrollTop = 0;
    let scrollAnimation = null;

    hoverTarget.addEventListener('wheel', (e) => {
        if (!tooltipBox.classList.contains('show')) return;

        e.preventDefault();

        if (!scrollAnimation) {
            currentScrollTop = tooltipBox.scrollTop;
            targetScrollTop = currentScrollTop;
        }

        targetScrollTop += e.deltaY;

        const maxScroll = tooltipBox.scrollHeight - tooltipBox.clientHeight;
        targetScrollTop = Math.max(0, Math.min(targetScrollTop, maxScroll));

        if (scrollAnimation) return;

        function animateScroll() {
            currentScrollTop += (targetScrollTop - currentScrollTop) * 0.15;

            tooltipBox.scrollTop = currentScrollTop;

            if (Math.abs(targetScrollTop - currentScrollTop) > 0.5) {
                scrollAnimation = requestAnimationFrame(animateScroll);
            } else {
                tooltipBox.scrollTop = targetScrollTop;
                currentScrollTop = targetScrollTop;
                scrollAnimation = null;
            }
        }

        scrollAnimation = requestAnimationFrame(animateScroll);
    }, { passive: false });

    document.addEventListener('click', (e) => {
        if (
            isPinned &&
            !hoverTarget.contains(e.target) &&
            !tooltipBox.contains(e.target)
        ) {
            isPinned = false;
            tooltipBox.classList.remove('show');
        }
    });
});

