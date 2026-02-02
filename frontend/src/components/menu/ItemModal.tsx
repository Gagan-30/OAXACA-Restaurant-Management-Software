import React, {useState, useEffect} from 'react';
import {Modal, Button, Form} from 'react-bootstrap';
import type {MenuItem} from '../../types/MenuItem';

interface Props {
    show: boolean;
    onHide: () => void;
    onSave: (item: Omit<MenuItem, 'id'>) => void; // always return without ID
    item?: MenuItem; // if present, edit mode
}

const ItemModal: React.FC<Props> = ({show, onHide, onSave, item}) => {
    const [name, setName] = useState('');
    const [description, setDescription] = useState('');
    const [price, setPrice] = useState<number>(0);
    const [category, setCategory] = useState<MenuItem['category']>('Appetizers');

    // Prefill fields if editing
    useEffect(() => {
        if (item) {
            // eslint-disable-next-line react-hooks/set-state-in-effect
            setName(item.name);
            setDescription(item.description);
            setPrice(item.price);
            setCategory(item.category);
        } else {
            setName('');
            setDescription('');
            setPrice(0);
            setCategory('Appetizers');
        }
    }, [item, show]);

    const handleSave = () => {
        if (!name.trim() || price <= 0) return;

        onSave({
            name: name.trim(), description: description.trim(), price, category, available: item?.available ?? true,
        });

        onHide();
    };

    return (<Modal show={show} onHide={onHide} centered>
            <Modal.Header closeButton>
                <Modal.Title>{item ? 'Edit Menu Item' : 'Add Menu Item'}</Modal.Title>
            </Modal.Header>

            <Modal.Body>
                <Form>
                    {/* Name */}
                    <Form.Group className="mb-3">
                        <Form.Label>Name</Form.Label>
                        <Form.Control
                            value={name}
                            onChange={(e) => setName(e.target.value)}
                            placeholder="Food name"
                        />
                    </Form.Group>

                    {/* Category */}
                    <Form.Group className="mb-3">
                        <Form.Label>Category</Form.Label>
                        <Form.Select
                            value={category}
                            onChange={(e) => setCategory(e.target.value as MenuItem['category'])}
                        >
                            <option value="Appetizers">Appetizers</option>
                            <option value="Main Course">Main Course</option>
                            <option value="Side">Side</option>
                            <option value="Dessert">Dessert</option>
                            <option value="Beverage">Beverage</option>
                        </Form.Select>
                    </Form.Group>

                    {/* Description */}
                    <Form.Group className="mb-3">
                        <Form.Label>Description</Form.Label>
                        <Form.Control
                            as="textarea"
                            rows={3}
                            value={description}
                            onChange={(e) => setDescription(e.target.value)}
                        />
                    </Form.Group>

                    {/* Price */}
                    <Form.Group className="mb-3">
                        <Form.Label>Price (£)</Form.Label>
                        <Form.Control
                            type="number"
                            step="0.01"
                            value={price}
                            onChange={(e) => setPrice(Number(e.target.value))}
                        />
                    </Form.Group>
                </Form>
            </Modal.Body>

            <Modal.Footer>
                <Button variant="secondary" onClick={onHide}>
                    Cancel
                </Button>
                <Button variant="primary" onClick={handleSave}>
                    {item ? 'Save Changes' : 'Add Item'}
                </Button>
            </Modal.Footer>
        </Modal>);
};

export default ItemModal;