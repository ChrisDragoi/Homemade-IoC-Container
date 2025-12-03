package ioC;

public interface IoCContainer {
    Object getBean(String id);
    <T> T getBean(Class<T> type);
}
