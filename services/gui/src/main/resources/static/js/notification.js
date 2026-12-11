const notificationBtn = document.getElementById('notificationBtn');
const notificationDropdown = document.getElementById('notificationDropdown');
const notificationList = document.getElementById('notificationList');
const notificationCount = document.getElementById('notificationCount');
const notificationSubtitle = document.getElementById('notificationSubtitle');
const clearBtn = document.getElementById('clearNotifications');

let notifications = [];
let isClearing = false;

const notificationConfig = {
    info: {
        icon: 'bi-info-circle-fill',
        title: 'Information'
    },
    warning: {
        icon: 'bi-exclamation-triangle-fill',
        title: 'Warning'
    },
    error: {
        icon: 'bi-x-circle-fill',
        title: 'Error'
    }
};

// Render all notifications
function renderNotifications() {

    notificationList.replaceChildren();

    const count = notifications.length;

    notificationCount.textContent = count > 99 ? '99+' : count;
    notificationCount.style.display = count ? 'flex' : 'none';

    notificationSubtitle.textContent = count
        ? `${count} notification${count === 1 ? '' : 's'}`
        : "You're all caught up";

    clearBtn.disabled = count === 0 || isClearing;

    if (count === 0) {
        const empty = document.createElement('div');
        empty.className = 'notification-empty';

        const icon = document.createElement('i');
        icon.className = 'bi bi-check-circle';

        const message = document.createElement('div');
        message.textContent = 'No notifications';

        empty.append(icon, message);
        notificationList.append(empty);

        return;
    }

    notifications.forEach(notif => {

        const config = notificationConfig[notif.type]
            || notificationConfig.info;

        const item = document.createElement('div');
        item.className = 'notification-item';

        const icon = document.createElement('div');
        icon.className = `notification-icon ${notif.type in notificationConfig ? notif.type : 'info'}`;

        const iconElement = document.createElement('i');
        iconElement.className = `bi ${config.icon}`;

        icon.append(iconElement);

        const content = document.createElement('div');
        content.className = 'notification-content';

        const message = document.createElement('div');
        message.className = 'notification-message';
        message.textContent = notif.message;

        const time = document.createElement('div');
        time.className = 'notification-time';
        time.textContent = notif.formattedTimestamp;

        content.append(message, time);
        item.append(icon, content);

        notificationList.append(item);
    });
}

// Add notification
function addNotification(id, message, type = 'info', formattedTimestamp) {

    // Prevent duplicates
    if (notifications.some(n => n.id === id)) {
        return;
    }

    notifications.unshift({
        id,
        message,
        type,
        formattedTimestamp
    });

    renderNotifications();
}

// Toggle dropdown
notificationBtn.addEventListener('click', (e) => {

    e.stopPropagation();

    const isOpen = notificationDropdown.classList.toggle('show');

    notificationBtn.setAttribute('aria-expanded', isOpen);
});

// Close dropdown when clicking outside
document.addEventListener('click', (e) => {

    if (!e.target.closest('.notification-wrapper')) {
        notificationDropdown.classList.remove('show');
        notificationBtn.setAttribute('aria-expanded', 'false');
    }
});

// Clear notifications
clearBtn.addEventListener('click', async () => {

    if (isClearing || notifications.length === 0) {
        return;
    }

    isClearing = true;
    renderNotifications();

    const ids = notifications.map(n => n.id);

    try {

        const response = await fetch('/api/v1/notifications', {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ ids })
        });

        if (!response.ok) {
            throw new Error(`HTTP error: ${response.status}`);
        }

        // Remove only notifications that were included in the request.
        const clearedIds = new Set(ids);

        notifications = notifications.filter(
            n => !clearedIds.has(n.id)
        );

    } catch (error) {

        console.error('Failed to clear notifications:', error);

    } finally {

        isClearing = false;
        renderNotifications();
    }
});

// Initial load
async function loadNotifications() {

    try {

        const response = await fetch('/api/v1/notifications');

        if (!response.ok) {
            throw new Error(`HTTP error: ${response.status}`);
        }

        const list = await response.json();

        notifications = list.map(n => ({
            id: n.id,
            message: n.message,
            type: n.type,
            formattedTimestamp: n.formattedDate
        }));

        renderNotifications();

    } catch (error) {

        console.error('Failed to load notifications:', error);
    }
}

loadNotifications();