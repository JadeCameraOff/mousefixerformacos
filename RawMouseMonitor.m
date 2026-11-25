#import <Cocoa/Cocoa.h>
#import <jni.h>
#import <pthread.h>

#define QUEUE_CAPACITY 256

static jint event_queue[QUEUE_CAPACITY];
static unsigned int queue_head = 0;
static unsigned int queue_tail = 0;
static pthread_mutex_t queue_mutex = PTHREAD_MUTEX_INITIALIZER;
static id event_monitor = nil;

static void enqueue_event(NSEvent *event) {
    jint button = (jint)[event buttonNumber];
    jint down = ([event type] == NSEventTypeOtherMouseDown) ? 1 : 0;
    jint packed = (button << 1) | down;
    pthread_mutex_lock(&queue_mutex);
    unsigned int next = (queue_tail + 1) % QUEUE_CAPACITY;
    if (next != queue_head) {
        event_queue[queue_tail] = packed;
        queue_tail = next;
    }
    pthread_mutex_unlock(&queue_mutex);
}

JNIEXPORT void JNICALL Java_ru_bestlion_mousefix_RawButtonBridge_install0(JNIEnv *env, jclass cls) {
    (void)env;
    (void)cls;
    dispatch_async(dispatch_get_main_queue(), ^{
        if (event_monitor != nil) return;
        NSEventMask mask = NSEventMaskOtherMouseDown | NSEventMaskOtherMouseUp;
        event_monitor = [NSEvent addLocalMonitorForEventsMatchingMask:mask handler:^NSEvent *(NSEvent *event) {
            enqueue_event(event);
            return event;
        }];
    });
}

JNIEXPORT jint JNICALL Java_ru_bestlion_mousefix_RawButtonBridge_poll0(JNIEnv *env, jclass cls) {
    (void)env;
    (void)cls;
    pthread_mutex_lock(&queue_mutex);
    if (queue_head == queue_tail) {
        pthread_mutex_unlock(&queue_mutex);
        return -1;
    }
    jint result = event_queue[queue_head];
    queue_head = (queue_head + 1) % QUEUE_CAPACITY;
    pthread_mutex_unlock(&queue_mutex);
    return result;
}
